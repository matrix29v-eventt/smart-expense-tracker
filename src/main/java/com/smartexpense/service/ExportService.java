package com.smartexpense.service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

public interface ExportService {

    void exportCsv(String email, LocalDate start, LocalDate end, HttpServletResponse response) throws IOException;

    void exportExcel(String email, LocalDate start, LocalDate end, HttpServletResponse response) throws IOException;

    void exportPdf(String email, LocalDate start, LocalDate end, HttpServletResponse response) throws IOException;
}