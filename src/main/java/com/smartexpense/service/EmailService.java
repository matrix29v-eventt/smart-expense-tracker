package com.smartexpense.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface EmailService {

    void sendBudgetExceededEmail(String to, String userName, BigDecimal spent, BigDecimal limit);

    void sendMonthlyReportEmail(String to, String userName, BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal savings);

    void sendReminderEmail(String to, String userName, String reminderTitle, LocalDate reminderDate);
}
