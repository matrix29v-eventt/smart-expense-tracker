package com.smartexpense.service;

import com.smartexpense.dto.ReminderRequest;
import com.smartexpense.dto.ReminderResponse;

import java.util.List;

public interface ReminderService {

    ReminderResponse createReminder(String email, ReminderRequest request);

    List<ReminderResponse> getRemindersByUser(String email);

    ReminderResponse getReminderById(String email, Long id);

    ReminderResponse updateReminder(String email, Long id, ReminderRequest request);

    void deleteReminder(String email, Long id);

    List<ReminderResponse> getPendingReminders(String email);

    ReminderResponse markAsCompleted(String email, Long id);
}
