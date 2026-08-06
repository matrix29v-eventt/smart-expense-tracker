package com.smartexpense.scheduler;

import com.smartexpense.entity.Reminder;
import com.smartexpense.entity.Reminder.ReminderStatus;
import com.smartexpense.entity.User;
import com.smartexpense.repository.ReminderRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {

    private final ReminderRepository reminderRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;

    @Scheduled(cron = "0 0 8 * * ?")
    public void processReminders() {
        log.info("Starting daily reminder processing...");
        LocalDate today = LocalDate.now();
        List<Reminder> pendingReminders = reminderRepository.findByReminderDateAndStatus(today, ReminderStatus.PENDING);

        for (Reminder reminder : pendingReminders) {
            User user = reminder.getUser();
            try {
                emailService.sendReminderEmail(
                        user.getEmail(),
                        user.getName(),
                        reminder.getTitle(),
                        reminder.getReminderDate()
                );
                reminder.setStatus(ReminderStatus.SENT);
                reminderRepository.save(reminder);
                log.info("Reminder '{}' sent to {}", reminder.getTitle(), user.getEmail());
            } catch (Exception e) {
                log.error("Failed to send reminder '{}' to {}", reminder.getTitle(), user.getEmail(), e);
            }
        }
        log.info("Daily reminder processing completed. Processed {} reminders.", pendingReminders.size());
    }
}
