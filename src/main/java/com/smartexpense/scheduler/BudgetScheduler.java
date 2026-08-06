package com.smartexpense.scheduler;

import com.smartexpense.entity.Budget;
import com.smartexpense.entity.User;
import com.smartexpense.repository.BudgetRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BudgetScheduler {

    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;
    private final EmailService emailService;

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkBudgetWarnings() {
        log.info("Starting daily budget check...");
        List<User> users = userRepository.findAll();
        YearMonth currentMonth = YearMonth.now();

        for (User user : users) {
            List<Budget> budgets = budgetRepository.findByUserIdAndMonth(user.getId(), currentMonth);

            for (Budget budget : budgets) {
                BigDecimal spent = budget.getSpentAmount();
                BigDecimal limit = budget.getLimitAmount();
                BigDecimal threshold = limit.multiply(BigDecimal.valueOf(0.8));

                if (spent.compareTo(threshold) > 0) {
                    log.warn("Budget warning: User {} has spent {} of {} limit for category {}",
                            user.getEmail(), spent, limit, budget.getCategory());
                    emailService.sendBudgetExceededEmail(
                            user.getEmail(),
                            user.getName(),
                            spent,
                            limit
                    );
                }
            }
        }
        log.info("Daily budget check completed.");
    }
}
