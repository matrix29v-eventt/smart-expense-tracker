package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.IncomeRequest;
import com.smartexpense.service.IncomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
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
@RequestMapping("/api/v1/incomes")
@RequiredArgsConstructor
@Tag(name = "Incomes", description = "Income management APIs")
public class IncomeController {

    private final IncomeService incomeService;

    @PostMapping
    @Operation(summary = "Create a new income", description = "Create a new income entry for the authenticated user")
    public ResponseEntity<ApiResponse> createIncome(Authentication authentication, @Valid @RequestBody IncomeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("Income created successfully")
                        .data(incomeService.createIncome(authentication.getName(), request))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all incomes", description = "Get paginated list of incomes for the authenticated user")
    public ResponseEntity<ApiResponse> getIncomes(Authentication authentication, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Incomes retrieved successfully")
                .data(incomeService.getIncomesByUser(authentication.getName(), pageable))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get income by ID", description = "Get a specific income entry by its ID")
    public ResponseEntity<ApiResponse> getIncomeById(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Income retrieved successfully")
                .data(incomeService.getIncomeById(authentication.getName(), id))
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an income", description = "Update an existing income entry by its ID")
    public ResponseEntity<ApiResponse> updateIncome(Authentication authentication, @PathVariable Long id, @Valid @RequestBody IncomeRequest request) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Income updated successfully")
                .data(incomeService.updateIncome(authentication.getName(), id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an income", description = "Delete an existing income entry by its ID")
    public ResponseEntity<ApiResponse> deleteIncome(Authentication authentication, @PathVariable Long id) {
        incomeService.deleteIncome(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Income deleted successfully")
                .build());
    }
}
