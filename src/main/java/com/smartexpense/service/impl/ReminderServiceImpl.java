package com.smartexpense.service.impl;

import com.smartexpense.dto.ReminderRequest;
import com.smartexpense.dto.ReminderResponse;
import com.smartexpense.entity.Reminder;
import com.smartexpense.entity.User;
import com.smartexpense.exception.BadRequestException;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.ReminderMapper;
import com.smartexpense.repository.ReminderRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderServiceImpl implements ReminderService {

    private final ReminderRepository reminderRepository;
    private final UserRepository userRepository;
    private final ReminderMapper reminderMapper;

    @Override
    @Transactional
    public ReminderResponse createReminder(String email, ReminderRequest request) {
        log.info("Creating reminder for user: {}", email);
        User user = findUserByEmail(email);
        Reminder reminder = Reminder.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .reminderDate(request.getReminderDate())
                .type(Reminder.ReminderType.valueOf(request.getType()))
                .status(Reminder.ReminderStatus.PENDING)
                .recurring(request.getRecurring() != null && request.getRecurring())
                .recurrencePattern(request.getRecurrencePattern() != null
                        ? Reminder.RecurrencePattern.valueOf(request.getRecurrencePattern())
                        : null)
                .user(user)
                .build();
        reminder = reminderRepository.save(reminder);
        log.info("Reminder created successfully with id: {}", reminder.getId());
        return reminderMapper.toReminderResponse(reminder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReminderResponse> getRemindersByUser(String email) {
        log.info("Fetching reminders for user: {}", email);
        User user = findUserByEmail(email);
        return reminderRepository.findByUserId(user.getId()).stream()
                .map(reminderMapper::toReminderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReminderResponse getReminderById(String email, Long id) {
        log.info("Fetching reminder {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + id));
        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Reminder does not belong to user");
        }
        return reminderMapper.toReminderResponse(reminder);
    }

    @Override
    @Transactional
    public ReminderResponse updateReminder(String email, Long id, ReminderRequest request) {
        log.info("Updating reminder {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + id));
        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Reminder does not belong to user");
        }
        reminder.setTitle(request.getTitle());
        reminder.setDescription(request.getDescription());
        reminder.setReminderDate(request.getReminderDate());
        reminder.setType(Reminder.ReminderType.valueOf(request.getType()));
        reminder.setRecurring(request.getRecurring() != null && request.getRecurring());
        if (request.getRecurrencePattern() != null) {
            reminder.setRecurrencePattern(Reminder.RecurrencePattern.valueOf(request.getRecurrencePattern()));
        }
        reminder = reminderRepository.save(reminder);
        log.info("Reminder updated successfully with id: {}", id);
        return reminderMapper.toReminderResponse(reminder);
    }

    @Override
    @Transactional
    public void deleteReminder(String email, Long id) {
        log.info("Deleting reminder {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + id));
        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Reminder does not belong to user");
        }
        reminderRepository.deleteById(id);
        log.info("Reminder deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReminderResponse> getPendingReminders(String email) {
        log.info("Fetching pending reminders for user: {}", email);
        User user = findUserByEmail(email);
        return reminderRepository.findByUserIdAndStatus(user.getId(), Reminder.ReminderStatus.PENDING).stream()
                .map(reminderMapper::toReminderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReminderResponse markAsCompleted(String email, Long id) {
        log.info("Marking reminder {} as completed for user: {}", id, email);
        User user = findUserByEmail(email);
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + id));
        if (!reminder.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Reminder does not belong to user");
        }
        reminder.setStatus(Reminder.ReminderStatus.COMPLETED);
        reminder = reminderRepository.save(reminder);
        log.info("Reminder marked as completed with id: {}", id);
        return reminderMapper.toReminderResponse(reminder);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
