package com.smartexpense.repository;

import com.smartexpense.entity.Reminder;
import com.smartexpense.entity.Reminder.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByUserId(Long userId);

    List<Reminder> findByUserIdAndStatus(Long userId, ReminderStatus status);

    List<Reminder> findByReminderDateAndStatus(LocalDate reminderDate, ReminderStatus status);

    List<Reminder> findByUserIdAndReminderDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
}
