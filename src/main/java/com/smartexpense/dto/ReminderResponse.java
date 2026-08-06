package com.smartexpense.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDate reminderDate;
    private String type;
    private String status;
    private Boolean recurring;
    private String recurrencePattern;
    private LocalDateTime createdAt;
}
