package com.smartexpense.controller;

import com.smartexpense.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/export")
@RequiredArgsConstructor
@Tag(name = "Export", description = "Data export APIs")
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/csv")
    @Operation(summary = "Export expenses as CSV", description = "Export expense data within a date range as CSV file")
    public void exportCsv(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletResponse response) throws IOException {
        exportService.exportCsv(authentication.getName(), start, end, response);
    }

    @GetMapping("/excel")
    @Operation(summary = "Export expenses as Excel", description = "Export expense data within a date range as Excel file")
    public void exportExcel(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletResponse response) throws IOException {
        exportService.exportExcel(authentication.getName(), start, end, response);
    }

    @GetMapping("/pdf")
    @Operation(summary = "Export expenses as PDF", description = "Export expense data within a date range as PDF file")
    public void exportPdf(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletResponse response) throws IOException {
        exportService.exportPdf(authentication.getName(), start, end, response);
    }
}
