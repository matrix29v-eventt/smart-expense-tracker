package com.smartexpense.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @jakarta.validation.constraints.Pattern(regexp = "^\\+?[0-9\\s\\-]{10,15}$", message = "Please provide a valid phone number")
    private String phone;
}
