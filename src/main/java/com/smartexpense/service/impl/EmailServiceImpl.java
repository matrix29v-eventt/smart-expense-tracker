package com.smartexpense.service.impl;

import com.smartexpense.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${email.from}")
    private String fromEmail;

    @Async
    @Override
    public void sendBudgetExceededEmail(String to, String userName, BigDecimal spent, BigDecimal limit) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Budget Warning - Smart Expense Tracker");

            String htmlContent = buildBudgetExceededHtml(userName, spent, limit);
            helper.setText(htmlContent, true);

            javaMailSender.send(message);
            log.info("Budget exceeded email sent to {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send budget exceeded email to {}", to, e);
        }
    }

    @Async
    @Override
    public void sendMonthlyReportEmail(String to, String userName, BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal savings) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Monthly Report - Smart Expense Tracker");

            String htmlContent = buildMonthlyReportHtml(userName, totalIncome, totalExpense, savings);
            helper.setText(htmlContent, true);

            javaMailSender.send(message);
            log.info("Monthly report email sent to {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send monthly report email to {}", to, e);
        }
    }

    @Async
    @Override
    public void sendReminderEmail(String to, String userName, String reminderTitle, LocalDate reminderDate) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Reminder - " + reminderTitle);

            String htmlContent = buildReminderHtml(userName, reminderTitle, reminderDate);
            helper.setText(htmlContent, true);

            javaMailSender.send(message);
            log.info("Reminder email sent to {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send reminder email to {}", to, e);
        }
    }

    private String buildBudgetExceededHtml(String userName, BigDecimal spent, BigDecimal limit) {
        BigDecimal percentage = spent.multiply(BigDecimal.valueOf(100)).divide(limit, 2, BigDecimal.ROUND_HALF_UP);
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                </head>
                <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                    <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
                        <div style="background-color: #e74c3c; color: #ffffff; padding: 20px; text-align: center;">
                            <h1 style="margin: 0;">Budget Warning</h1>
                        </div>
                        <div style="padding: 30px;">
                            <p style="font-size: 16px; color: #333;">Hi %s,</p>
                            <p style="font-size: 16px; color: #333;">Your spending has exceeded 80%% of your budget for this month.</p>
                            <div style="background-color: #f9f9f9; border-left: 4px solid #e74c3c; padding: 15px; margin: 20px 0;">
                                <p style="margin: 5px 0; color: #555;"><strong>Spent:</strong> $%s</p>
                                <p style="margin: 5px 0; color: #555;"><strong>Budget Limit:</strong> $%s</p>
                                <p style="margin: 5px 0; color: #e74c3c;"><strong>Usage:</strong> %s%%</p>
                            </div>
                            <p style="font-size: 16px; color: #333;">Please review your expenses and adjust your spending accordingly.</p>
                            <p style="font-size: 14px; color: #999; margin-top: 30px;">- Smart Expense Tracker Team</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(userName, spent.toPlainString(), limit.toPlainString(), percentage.toPlainString());
    }

    private String buildMonthlyReportHtml(String userName, BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal savings) {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                </head>
                <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                    <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
                        <div style="background-color: #2ecc71; color: #ffffff; padding: 20px; text-align: center;">
                            <h1 style="margin: 0;">Monthly Report - %s</h1>
                        </div>
                        <div style="padding: 30px;">
                            <p style="font-size: 16px; color: #333;">Hi %s,</p>
                            <p style="font-size: 16px; color: #333;">Here is your financial summary for %s:</p>
                            <div style="background-color: #f9f9f9; border-left: 4px solid #2ecc71; padding: 15px; margin: 20px 0;">
                                <p style="margin: 5px 0; color: #555;"><strong>Total Income:</strong> $%s</p>
                                <p style="margin: 5px 0; color: #555;"><strong>Total Expense:</strong> $%s</p>
                                <p style="margin: 5px 0; color: #2ecc71;"><strong>Savings:</strong> $%s</p>
                            </div>
                            <p style="font-size: 16px; color: #333;">Keep up the good work managing your finances!</p>
                            <p style="font-size: 14px; color: #999; margin-top: 30px;">- Smart Expense Tracker Team</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(month, userName, month, totalIncome.toPlainString(), totalExpense.toPlainString(), savings.toPlainString());
    }

    private String buildReminderHtml(String userName, String reminderTitle, LocalDate reminderDate) {
        String formattedDate = reminderDate.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                </head>
                <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                    <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
                        <div style="background-color: #3498db; color: #ffffff; padding: 20px; text-align: center;">
                            <h1 style="margin: 0;">Reminder</h1>
                        </div>
                        <div style="padding: 30px;">
                            <p style="font-size: 16px; color: #333;">Hi %s,</p>
                            <p style="font-size: 16px; color: #333;">This is a reminder for:</p>
                            <div style="background-color: #f9f9f9; border-left: 4px solid #3498db; padding: 15px; margin: 20px 0;">
                                <p style="margin: 5px 0; color: #333;"><strong>%s</strong></p>
                                <p style="margin: 5px 0; color: #555;"><strong>Date:</strong> %s</p>
                            </div>
                            <p style="font-size: 14px; color: #999; margin-top: 30px;">- Smart Expense Tracker Team</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(userName, reminderTitle, formattedDate);
    }
}
