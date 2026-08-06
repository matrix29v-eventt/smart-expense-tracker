package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.dto.CategoryRequest;
import com.smartexpense.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Category management APIs")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new category", description = "Create a new expense category (ADMIN only)")
    public ResponseEntity<ApiResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("Category created successfully")
                        .data(categoryService.createCategory(request))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all categories", description = "Get all expense categories")
    public ResponseEntity<ApiResponse> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Categories retrieved successfully")
                .data(categoryService.getAllCategories())
                .build());
    }

    @GetMapping("/active")
    @Operation(summary = "Get active categories", description = "Get all active expense categories")
    public ResponseEntity<ApiResponse> getActiveCategories() {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Active categories retrieved successfully")
                .data(categoryService.getActiveCategories())
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Get a specific category by its ID")
    public ResponseEntity<ApiResponse> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Category retrieved successfully")
                .data(categoryService.getCategoryById(id))
                .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a category", description = "Update an existing category (ADMIN only)")
    public ResponseEntity<ApiResponse> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Category updated successfully")
                .data(categoryService.updateCategory(id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a category", description = "Delete an existing category (ADMIN only)")
    public ResponseEntity<ApiResponse> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Category deleted successfully")
                .build());
    }
}
