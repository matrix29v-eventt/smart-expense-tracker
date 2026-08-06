package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.BudgetRequest;
import com.smartexpense.service.BudgetService;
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
@RequestMapping("/api/v1/budgets")
@RequiredArgsConstructor
@Tag(name = "Budgets", description = "Budget management APIs")
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    @Operation(summary = "Create a new budget", description = "Create a new budget for the authenticated user")
    public ResponseEntity<ApiResponse> createBudget(Authentication authentication, @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("Budget created successfully")
                        .data(budgetService.createBudget(authentication.getName(), request))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all budgets", description = "Get all budgets for the authenticated user")
    public ResponseEntity<ApiResponse> getBudgets(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Budgets retrieved successfully")
                .data(budgetService.getBudgetsByUser(authentication.getName()))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get budget by ID", description = "Get a specific budget by its ID")
    public ResponseEntity<ApiResponse> getBudgetById(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Budget retrieved successfully")
                .data(budgetService.getBudgetById(authentication.getName(), id))
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a budget", description = "Update an existing budget by its ID")
    public ResponseEntity<ApiResponse> updateBudget(Authentication authentication, @PathVariable Long id, @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Budget updated successfully")
                .data(budgetService.updateBudget(authentication.getName(), id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a budget", description = "Delete an existing budget by its ID")
    public ResponseEntity<ApiResponse> deleteBudget(Authentication authentication, @PathVariable Long id) {
        budgetService.deleteBudget(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Budget deleted successfully")
                .build());
    }

    @GetMapping("/current")
    @Operation(summary = "Get current month budget", description = "Get the budget for the current month")
    public ResponseEntity<ApiResponse> getCurrentMonthBudget(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Current month budget retrieved successfully")
                .data(budgetService.getCurrentMonthBudget(authentication.getName()))
                .build());
    }

    @GetMapping("/check/{categoryId}")
    @Operation(summary = "Check budget exceeded", description = "Check if a budget for a specific category has been exceeded")
    public ResponseEntity<ApiResponse> checkBudgetExceeded(Authentication authentication, @PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Budget check completed successfully")
                .data(budgetService.checkBudgetExceeded(authentication.getName(), categoryId))
                .build());
    }
}
