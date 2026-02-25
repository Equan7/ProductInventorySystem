package com.inventory.servlet;

import com.inventory.dao.ProductDAO;
import com.inventory.dao.CategoryDAO;
import com.inventory.model.Product;
import com.inventory.model.Category;
import com.inventory.model.User;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/export-products")
public class ExportProductServlet extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final SimpleDateFormat fileDateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String format = request.getParameter("format");

        try {
            if ("pdf".equals(format)) {
                exportToPDF(response, currentUser);
            } else if ("excel".equals(format)) {
                exportToExcel(response, currentUser);
            } else {
                response.sendRedirect(request.getContextPath() + "/products");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error generating export: " + e.getMessage());
        }
    }

    // ==================== PDF EXPORT ====================

    private void exportToPDF(HttpServletResponse response, User currentUser) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=inventory_report_" + fileDateFormat.format(new Date()) + ".pdf");

        List<Product> products = productDAO.getAllProducts();
        BigDecimal totalValue = productDAO.getTotalInventoryValue();
        Map<String, Long> categoryStats = getCategoryStatistics(products);

        try (OutputStream os = response.getOutputStream()) {
            PdfWriter writer = new PdfWriter(os);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Title
            Paragraph title = new Paragraph("PRODUCT INVENTORY REPORT")
                    .setBold()
                    .setFontSize(24)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10);
            document.add(title);

            // Company/System Info
            Paragraph company = new Paragraph("Inventory Management System")
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(5);
            document.add(company);

            // Date and User
            Paragraph generated = new Paragraph("Generated: " + dateFormat.format(new Date()) +
                    " by " + currentUser.getUsername())
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setItalic()
                    .setMarginBottom(20);
            document.add(generated);

            // Summary Statistics Section
            Paragraph summaryTitle = new Paragraph("SUMMARY STATISTICS")
                    .setBold()
                    .setFontSize(16)
                    .setUnderline()
                    .setMarginBottom(10);
            document.add(summaryTitle);

            // Statistics Table
            float[] statColWidths = {1, 2};
            Table statTable = new Table(UnitValue.createPercentArray(statColWidths))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            addStatRowToPDF(statTable, "Total Products:", String.valueOf(products.size()));
            addStatRowToPDF(statTable, "Total Categories:", String.valueOf(categoryStats.size()));
            addStatRowToPDF(statTable, "Total Quantity:", String.valueOf(getTotalQuantity(products)));
            addStatRowToPDF(statTable, "Total Inventory Value:", "RM " + String.format("%,.2f", totalValue));

            document.add(statTable);

            // Category Breakdown
            if (!categoryStats.isEmpty()) {
                Paragraph categoryTitle = new Paragraph("CATEGORY BREAKDOWN")
                        .setBold()
                        .setFontSize(14)
                        .setUnderline()
                        .setMarginBottom(10);
                document.add(categoryTitle);

                float[] catColWidths = {2, 1, 2};
                Table catTable = new Table(UnitValue.createPercentArray(catColWidths))
                        .useAllAvailableWidth()
                        .setMarginBottom(20);

                // Headers
                catTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("Category")).setBold().setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));
                catTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("Count")).setBold().setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));
                catTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("Total Value")).setBold().setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));

                // Data
                for (Map.Entry<String, Long> entry : categoryStats.entrySet()) {
                    catTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(entry.getKey())));
                    catTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(entry.getValue()))).setTextAlignment(TextAlignment.CENTER));

                    BigDecimal categoryTotal = products.stream()
                            .filter(p -> entry.getKey().equals(p.getCategoryName()))
                            .map(p -> p.getPrice().multiply(new BigDecimal(p.getQuantity())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    catTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("RM " + String.format("%,.2f", categoryTotal))).setTextAlignment(TextAlignment.RIGHT));
                }
                document.add(catTable);
            }

            // Products Table
            Paragraph productsTitle = new Paragraph("PRODUCT LIST")
                    .setBold()
                    .setFontSize(14)
                    .setUnderline()
                    .setMarginBottom(10);
            document.add(productsTitle);

            float[] columnWidths = {1, 3, 3, 2, 1, 2, 2};
            Table table = new Table(UnitValue.createPercentArray(columnWidths))
                    .useAllAvailableWidth();

            // Table Headers
            String[] headers = {"ID", "Name", "Description", "Price (RM)", "Qty", "Category", "Total (RM)"};
            for (String header : headers) {
                table.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(header))
                        .setBold()
                        .setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY)
                        .setTextAlignment(TextAlignment.CENTER));
            }

            // Table Data
            for (Product p : products) {
                BigDecimal totalPerProduct = p.getPrice().multiply(new BigDecimal(p.getQuantity()));

                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(p.getId())))
                        .setTextAlignment(TextAlignment.CENTER));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(p.getName())));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(p.getDescription() != null ? p.getDescription() : "-")));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.format("%,.2f", p.getPrice())))
                        .setTextAlignment(TextAlignment.RIGHT));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(p.getQuantity())))
                        .setTextAlignment(TextAlignment.CENTER));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(p.getCategoryName() != null ? p.getCategoryName() : "Uncategorized")));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.format("%,.2f", totalPerProduct)))
                        .setTextAlignment(TextAlignment.RIGHT));
            }

            document.add(table);

            // Grand Total
            Paragraph grandTotal = new Paragraph("GRAND TOTAL INVENTORY VALUE: RM " +
                    String.format("%,.2f", totalValue))
                    .setBold()
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginTop(20);
            document.add(grandTotal);

            // Footer
            Paragraph footer = new Paragraph("Report generated by Inventory Management System. " +
                    "This is a computer-generated document.")
                    .setItalic()
                    .setFontSize(8)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(30);
            document.add(footer);

            document.close();
        }
    }

    private void addStatRowToPDF(Table table, String label, String value) {
        table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(label)).setBold());
        table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(value)).setTextAlignment(TextAlignment.RIGHT));
    }

    // ==================== EXCEL EXPORT ====================

    private void exportToExcel(HttpServletResponse response, User currentUser) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment; filename=inventory_report_" + fileDateFormat.format(new Date()) + ".xlsx");

        List<Product> products = productDAO.getAllProducts();
        List<Category> categories = categoryDAO.getAllCategories();
        BigDecimal totalValue = productDAO.getTotalInventoryValue();
        Map<String, Long> categoryStats = getCategoryStatistics(products);

        try (Workbook workbook = new XSSFWorkbook()) {
            // Create sheets
            Sheet summarySheet = workbook.createSheet("Summary");
            Sheet productsSheet = workbook.createSheet("Products");
            Sheet categoriesSheet = workbook.createSheet("Categories");

            // Create styles
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);
            CellStyle centerStyle = createCenterStyle(workbook);
            CellStyle boldStyle = createBoldStyle(workbook);

            // ===== SUMMARY SHEET =====
            createSummarySheet(summarySheet, headerStyle, titleStyle, dateStyle, currencyStyle,
                    boldStyle, products, categories, categoryStats, totalValue, currentUser);

            // ===== PRODUCTS SHEET =====
            createProductsSheet(productsSheet, headerStyle, currencyStyle, centerStyle, products, totalValue);

            // ===== CATEGORIES SHEET =====
            createCategoriesSheet(categoriesSheet, headerStyle, currencyStyle, categories, products);

            // Auto-size columns
            for (int i = 0; i < 7; i++) {
                productsSheet.autoSizeColumn(i);
                categoriesSheet.autoSizeColumn(i);
            }
            for (int i = 0; i < 4; i++) {
                summarySheet.autoSizeColumn(i);
            }

            // Write to response
            workbook.write(response.getOutputStream());
        }
    }

    private void createSummarySheet(Sheet sheet, CellStyle headerStyle, CellStyle titleStyle,
                                    CellStyle dateStyle, CellStyle currencyStyle, CellStyle boldStyle,
                                    List<Product> products, List<Category> categories,
                                    Map<String, Long> categoryStats, BigDecimal totalValue, User currentUser) {

        int rowNum = 0;

        // Title
        Row titleRow = sheet.createRow(rowNum++);
        org.apache.poi.ss.usermodel.Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("INVENTORY MANAGEMENT SYSTEM - SUMMARY REPORT");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 3));

        // Blank row
        rowNum++;

        // Generated Info
        Row dateRow = sheet.createRow(rowNum++);
        dateRow.createCell(0).setCellValue("Generated Date:");
        org.apache.poi.ss.usermodel.Cell dateCell = dateRow.createCell(1);
        dateCell.setCellValue(dateFormat.format(new Date()));
        dateCell.setCellStyle(dateStyle);

        Row userRow = sheet.createRow(rowNum++);
        userRow.createCell(0).setCellValue("Generated By:");
        userRow.createCell(1).setCellValue(currentUser.getUsername() + " (" + currentUser.getFullName() + ")");

        // Blank row
        rowNum++;

        // Statistics Title
        Row statsTitleRow = sheet.createRow(rowNum++);
        statsTitleRow.createCell(0).setCellValue("STATISTICS");
        statsTitleRow.getCell(0).setCellStyle(headerStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(rowNum-1, rowNum-1, 0, 1));

        // Statistics
        addStatRow(sheet, rowNum++, "Total Products:", products.size(), boldStyle);
        addStatRow(sheet, rowNum++, "Total Categories:", categories.size(), boldStyle);
        addStatRow(sheet, rowNum++, "Total Quantity:", getTotalQuantity(products), boldStyle);

        Row totalRow = sheet.createRow(rowNum++);
        totalRow.createCell(0).setCellValue("TOTAL INVENTORY VALUE:");
        totalRow.getCell(0).setCellStyle(boldStyle);
        org.apache.poi.ss.usermodel.Cell totalValueCell = totalRow.createCell(1);
        totalValueCell.setCellValue(totalValue.doubleValue());
        totalValueCell.setCellStyle(currencyStyle);

        // Blank row
        rowNum++;

        // Category Summary Title
        Row catTitleRow = sheet.createRow(rowNum++);
        catTitleRow.createCell(0).setCellValue("CATEGORY SUMMARY");
        catTitleRow.getCell(0).setCellStyle(headerStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(rowNum-1, rowNum-1, 0, 2));

        // Category Headers
        Row catHeaderRow = sheet.createRow(rowNum++);
        String[] catHeaders = {"Category", "Product Count", "Total Value"};
        for (int i = 0; i < catHeaders.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = catHeaderRow.createCell(i);
            cell.setCellValue(catHeaders[i]);
            cell.setCellStyle(headerStyle);
        }

        // Category Data
        for (Map.Entry<String, Long> entry : categoryStats.entrySet()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(entry.getKey());

            org.apache.poi.ss.usermodel.Cell countCell = row.createCell(1);
            countCell.setCellValue(entry.getValue());
            countCell.setCellStyle(createCenterStyle(sheet.getWorkbook()));

            BigDecimal categoryTotal = products.stream()
                    .filter(p -> entry.getKey().equals(p.getCategoryName()))
                    .map(p -> p.getPrice().multiply(new BigDecimal(p.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            org.apache.poi.ss.usermodel.Cell catTotalCell = row.createCell(2);
            catTotalCell.setCellValue(categoryTotal.doubleValue());
            catTotalCell.setCellStyle(currencyStyle);
        }
    }

    private void createProductsSheet(Sheet sheet, CellStyle headerStyle, CellStyle currencyStyle,
                                     CellStyle centerStyle, List<Product> products, BigDecimal totalValue) {

        // Headers
        String[] headers = {"ID", "Name", "Description", "Price (RM)", "Quantity", "Category", "Total Value (RM)"};
        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows
        int rowNum = 1;
        for (Product p : products) {
            Row row = sheet.createRow(rowNum++);

            BigDecimal totalPerProduct = p.getPrice().multiply(new BigDecimal(p.getQuantity()));

            row.createCell(0).setCellValue(p.getId());
            row.createCell(1).setCellValue(p.getName());
            row.createCell(2).setCellValue(p.getDescription() != null ? p.getDescription() : "-");

            org.apache.poi.ss.usermodel.Cell priceCell = row.createCell(3);
            priceCell.setCellValue(p.getPrice().doubleValue());
            priceCell.setCellStyle(currencyStyle);

            org.apache.poi.ss.usermodel.Cell qtyCell = row.createCell(4);
            qtyCell.setCellValue(p.getQuantity());
            qtyCell.setCellStyle(centerStyle);

            row.createCell(5).setCellValue(p.getCategoryName() != null ? p.getCategoryName() : "Uncategorized");

            org.apache.poi.ss.usermodel.Cell totalCell = row.createCell(6);
            totalCell.setCellValue(totalPerProduct.doubleValue());
            totalCell.setCellStyle(currencyStyle);
        }

        // Total row
        Row totalRow = sheet.createRow(rowNum + 1);
        totalRow.createCell(5).setCellValue("GRAND TOTAL:");

        CellStyle boldStyle = sheet.getWorkbook().createCellStyle();
        Font boldFont = sheet.getWorkbook().createFont();
        boldFont.setBold(true);
        boldStyle.setFont(boldFont);
        totalRow.getCell(5).setCellStyle(boldStyle);

        org.apache.poi.ss.usermodel.Cell grandTotalCell = totalRow.createCell(6);
        grandTotalCell.setCellValue(totalValue.doubleValue());
        grandTotalCell.setCellStyle(currencyStyle);
    }

    private void createCategoriesSheet(Sheet sheet, CellStyle headerStyle, CellStyle currencyStyle,
                                       List<Category> categories, List<Product> products) {

        // Headers
        String[] headers = {"ID", "Category Name", "Description", "Product Count", "Total Value"};
        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows
        int rowNum = 1;
        for (Category cat : categories) {
            Row row = sheet.createRow(rowNum++);

            long productCount = products.stream()
                    .filter(p -> cat.getName().equals(p.getCategoryName()))
                    .count();

            BigDecimal categoryTotal = products.stream()
                    .filter(p -> cat.getName().equals(p.getCategoryName()))
                    .map(p -> p.getPrice().multiply(new BigDecimal(p.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            row.createCell(0).setCellValue(cat.getId());
            row.createCell(1).setCellValue(cat.getName());
            row.createCell(2).setCellValue(cat.getDescription() != null ? cat.getDescription() : "-");

            org.apache.poi.ss.usermodel.Cell countCell = row.createCell(3);
            countCell.setCellValue(productCount);

            org.apache.poi.ss.usermodel.Cell totalCell = row.createCell(4);
            totalCell.setCellValue(categoryTotal.doubleValue());
            totalCell.setCellStyle(currencyStyle);
        }
    }

    // ==================== HELPER METHODS ====================

    private Map<String, Long> getCategoryStatistics(List<Product> products) {
        return products.stream()
                .filter(p -> p.getCategoryName() != null)
                .collect(Collectors.groupingBy(
                        Product::getCategoryName,
                        Collectors.counting()
                ));
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        style.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("RM #,##0.00"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle createCenterStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createBoldStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private void addStatRow(Sheet sheet, int rowNum, String label, Object value, CellStyle boldStyle) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        row.getCell(0).setCellStyle(boldStyle);

        if (value instanceof Integer) {
            org.apache.poi.ss.usermodel.Cell cell = row.createCell(1);
            cell.setCellValue((Integer) value);
        } else if (value instanceof Double) {
            org.apache.poi.ss.usermodel.Cell cell = row.createCell(1);
            cell.setCellValue((Double) value);
        } else if (value instanceof String) {
            org.apache.poi.ss.usermodel.Cell cell = row.createCell(1);
            cell.setCellValue((String) value);
        }
    }

    private int getCategoryCount(List<Product> products) {
        return (int) products.stream()
                .map(p -> p.getCategoryName())
                .filter(name -> name != null)
                .distinct()
                .count();
    }

    private int getTotalQuantity(List<Product> products) {
        return products.stream()
                .mapToInt(p -> p.getQuantity())
                .sum();
    }

    private String getCurrentDateTime() {
        return fileDateFormat.format(new Date());
    }
}