package com.smartexpense.service.impl;

import com.smartexpense.entity.Expense;
import com.smartexpense.entity.User;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.ExportService;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportServiceImpl implements ExportService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public void exportCsv(String email, LocalDate start, LocalDate end, HttpServletResponse response) throws IOException {
        log.info("Exporting CSV for user: {} between {} and {}", email, start, end);
        User user = findUserByEmail(email);
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), start, end);
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"expenses_" + start + "_" + end + ".csv\"");
        PrintWriter writer = response.getWriter();
        writer.println("ID,Title,Description,Amount,Date,Payment Method,Category,Reference");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Expense expense : expenses) {
            writer.println(String.format("%d,\"%s\",\"%s\",%s,%s,%s,\"%s\",\"%s\"",
                    expense.getId(),
                    escapeCsv(expense.getTitle()),
                    escapeCsv(expense.getDescription() != null ? expense.getDescription() : ""),
                    expense.getAmount().toPlainString(),
                    expense.getDate().format(formatter),
                    expense.getPaymentMethod().name(),
                    escapeCsv(expense.getCategory().getName()),
                    escapeCsv(expense.getReference() != null ? expense.getReference() : "")));
        }
        writer.flush();
        log.info("CSV export completed with {} records", expenses.size());
    }

    @Override
    @Transactional(readOnly = true)
    public void exportExcel(String email, LocalDate start, LocalDate end, HttpServletResponse response) throws IOException {
        log.info("Exporting Excel for user: {} between {} and {}", email, start, end);
        User user = findUserByEmail(email);
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), start, end);
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Expenses");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Title", "Description", "Amount", "Date", "Payment Method", "Category", "Reference"};
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            int rowNum = 1;
            for (Expense expense : expenses) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(expense.getId());
                row.createCell(1).setCellValue(expense.getTitle());
                row.createCell(2).setCellValue(expense.getDescription() != null ? expense.getDescription() : "");
                row.createCell(3).setCellValue(expense.getAmount().doubleValue());
                row.createCell(4).setCellValue(expense.getDate().format(formatter));
                row.createCell(5).setCellValue(expense.getPaymentMethod().name());
                row.createCell(6).setCellValue(expense.getCategory().getName());
                row.createCell(7).setCellValue(expense.getReference() != null ? expense.getReference() : "");
            }
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(outputStream);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"expenses_" + start + "_" + end + ".xlsx\"");
            response.getOutputStream().write(outputStream.toByteArray());
            response.getOutputStream().flush();
            log.info("Excel export completed with {} records", expenses.size());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void exportPdf(String email, LocalDate start, LocalDate end, HttpServletResponse response) throws IOException {
        log.info("Exporting PDF for user: {} between {} and {}", email, start, end);
        User user = findUserByEmail(email);
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), start, end);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter pdfWriter = new PdfWriter(outputStream);
        PdfDocument pdfDocument = new PdfDocument(pdfWriter);
        Document document = new Document(pdfDocument);
        document.add(new Paragraph("Expense Report"));
        document.add(new Paragraph("User: " + user.getName()));
        document.add(new Paragraph("Period: " + start + " to " + end));
        document.add(new Paragraph(" "));
        Table table = new Table(UnitValue.createPercentArray(7)).useAllAvailableWidth();
        DeviceRgb headerBg = new DeviceRgb(52, 73, 94);
        String[] headers = {"Title", "Amount", "Date", "Payment Method", "Category", "Description", "Reference"};
        for (String header : headers) {
            Cell cell = new Cell().add(new Paragraph(header));
            cell.setBackgroundColor(headerBg);
            cell.setFontColor(ColorConstants.WHITE);
            cell.setBold();
            table.addHeaderCell(cell);
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            table.addCell(new Cell().add(new Paragraph(expense.getTitle())));
            table.addCell(new Cell().add(new Paragraph(expense.getAmount().toPlainString())));
            table.addCell(new Cell().add(new Paragraph(expense.getDate().format(formatter))));
            table.addCell(new Cell().add(new Paragraph(expense.getPaymentMethod().name())));
            table.addCell(new Cell().add(new Paragraph(expense.getCategory().getName())));
            table.addCell(new Cell().add(new Paragraph(expense.getDescription() != null ? expense.getDescription() : "")));
            table.addCell(new Cell().add(new Paragraph(expense.getReference() != null ? expense.getReference() : "")));
            total = total.add(expense.getAmount());
        }
        document.add(table);
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Total: " + total.toPlainString()).setBold());
        document.close();
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"expenses_" + start + "_" + end + ".pdf\"");
        response.getOutputStream().write(outputStream.toByteArray());
        response.getOutputStream().flush();
        log.info("PDF export completed with {} records", expenses.size());
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}