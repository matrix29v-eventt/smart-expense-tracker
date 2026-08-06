package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.ReminderRequest;
import com.smartexpense.service.ReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reminders")
@RequiredArgsConstructor
@Tag(name = "Reminders", description = "Reminder management APIs")
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    @Operation(summary = "Create a new reminder", description = "Create a new reminder for the authenticated user")
    public ResponseEntity<ApiResponse> createReminder(Authentication authentication, @Valid @RequestBody ReminderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("Reminder created successfully")
                        .data(reminderService.createReminder(authentication.getName(), request))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all reminders", description = "Get all reminders for the authenticated user")
    public ResponseEntity<ApiResponse> getReminders(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Reminders retrieved successfully")
                .data(reminderService.getRemindersByUser(authentication.getName()))
                .build());
    }

    @GetMapping("/pending")
    @Operation(summary = "Get pending reminders", description = "Get all pending reminders for the authenticated user")
    public ResponseEntity<ApiResponse> getPendingReminders(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Pending reminders retrieved successfully")
                .data(reminderService.getPendingReminders(authentication.getName()))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get reminder by ID", description = "Get a specific reminder by its ID")
    public ResponseEntity<ApiResponse> getReminderById(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Reminder retrieved successfully")
                .data(reminderService.getReminderById(authentication.getName(), id))
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a reminder", description = "Update an existing reminder by its ID")
    public ResponseEntity<ApiResponse> updateReminder(Authentication authentication, @PathVariable Long id, @Valid @RequestBody ReminderRequest request) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Reminder updated successfully")
                .data(reminderService.updateReminder(authentication.getName(), id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a reminder", description = "Delete an existing reminder by its ID")
    public ResponseEntity<ApiResponse> deleteReminder(Authentication authentication, @PathVariable Long id) {
        reminderService.deleteReminder(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Reminder deleted successfully")
                .build());
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "Mark reminder as completed", description = "Mark a reminder as completed")
    public ResponseEntity<ApiResponse> markAsCompleted(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Reminder marked as completed successfully")
                .data(reminderService.markAsCompleted(authentication.getName(), id))
                .build());
    }
}
