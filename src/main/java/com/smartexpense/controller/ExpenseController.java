package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.ExpenseRequest;
import com.smartexpense.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
@Tag(name = "Expenses", description = "Expense management APIs")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @Operation(summary = "Create a new expense", description = "Create a new expense for the authenticated user")
    public ResponseEntity<ApiResponse> createExpense(Authentication authentication, @Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("Expense created successfully")
                        .data(expenseService.createExpense(authentication.getName(), request))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all expenses", description = "Get paginated list of expenses for the authenticated user")
    public ResponseEntity<ApiResponse> getExpenses(
            Authentication authentication,
            @RequestParam Optional<Integer> page,
            @RequestParam Optional<Integer> size,
            @RequestParam Optional<String> sortBy) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Expenses retrieved successfully")
                .data(expenseService.getExpensesByUser(authentication.getName(),
                        org.springframework.data.domain.PageRequest.of(
                                page.orElse(0), size.orElse(10),
                                org.springframework.data.domain.Sort.by(sortBy.orElse("date")))))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID", description = "Get a specific expense by its ID")
    public ResponseEntity<ApiResponse> getExpenseById(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Expense retrieved successfully")
                .data(expenseService.getExpenseById(authentication.getName(), id))
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an expense", description = "Update an existing expense by its ID")
    public ResponseEntity<ApiResponse> updateExpense(Authentication authentication, @PathVariable Long id, @Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Expense updated successfully")
                .data(expenseService.updateExpense(authentication.getName(), id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an expense", description = "Delete an existing expense by its ID")
    public ResponseEntity<ApiResponse> deleteExpense(Authentication authentication, @PathVariable Long id) {
        expenseService.deleteExpense(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Expense deleted successfully")
                .build());
    }

    @GetMapping("/search")
    @Operation(summary = "Search expenses", description = "Search expenses by keyword")
    public ResponseEntity<ApiResponse> searchExpenses(Authentication authentication, @RequestParam String keyword, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Expenses retrieved successfully")
                .data(expenseService.searchExpenses(authentication.getName(), keyword, pageable))
                .build());
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter expenses by date range", description = "Get expenses within a specific date range")
    public ResponseEntity<ApiResponse> getExpensesByDateRange(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Expenses retrieved successfully")
                .data(expenseService.getExpensesByDateRange(authentication.getName(), start, end, pageable))
                .build());
    }
}
