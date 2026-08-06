package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.SavingsGoalRequest;
import com.smartexpense.service.SavingsGoalService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/savings-goals")
@RequiredArgsConstructor
@Tag(name = "Savings Goals", description = "Savings goal management APIs")
public class SavingsGoalController {

    private final SavingsGoalService savingsGoalService;

    @PostMapping
    @Operation(summary = "Create a new savings goal", description = "Create a new savings goal for the authenticated user")
    public ResponseEntity<ApiResponse> createSavingsGoal(Authentication authentication, @Valid @RequestBody SavingsGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("Savings goal created successfully")
                        .data(savingsGoalService.createSavingsGoal(authentication.getName(), request))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all savings goals", description = "Get all savings goals for the authenticated user")
    public ResponseEntity<ApiResponse> getSavingsGoals(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Savings goals retrieved successfully")
                .data(savingsGoalService.getSavingsGoalsByUser(authentication.getName()))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get savings goal by ID", description = "Get a specific savings goal by its ID")
    public ResponseEntity<ApiResponse> getSavingsGoalById(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Savings goal retrieved successfully")
                .data(savingsGoalService.getSavingsGoalById(authentication.getName(), id))
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a savings goal", description = "Update an existing savings goal by its ID")
    public ResponseEntity<ApiResponse> updateSavingsGoal(Authentication authentication, @PathVariable Long id, @Valid @RequestBody SavingsGoalRequest request) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Savings goal updated successfully")
                .data(savingsGoalService.updateSavingsGoal(authentication.getName(), id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a savings goal", description = "Delete an existing savings goal by its ID")
    public ResponseEntity<ApiResponse> deleteSavingsGoal(Authentication authentication, @PathVariable Long id) {
        savingsGoalService.deleteSavingsGoal(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Savings goal deleted successfully")
                .build());
    }

    @PutMapping("/{id}/add")
    @Operation(summary = "Add amount to savings goal", description = "Add a specified amount to a savings goal")
    public ResponseEntity<ApiResponse> addToSavingsGoal(Authentication authentication, @PathVariable Long id, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Amount added to savings goal successfully")
                .data(savingsGoalService.addToSavingsGoal(authentication.getName(), id, amount))
                .build());
    }
}
