package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.entity.FileUpload;
import com.smartexpense.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "File upload and management APIs")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/upload")
    @Operation(summary = "Upload a file", description = "Upload a file (receipt, invoice, bill, etc.)")
    public ResponseEntity<ApiResponse> uploadFile(
            Authentication authentication,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") FileUpload.FileType type) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("File uploaded successfully")
                        .data(fileUploadService.uploadFile(authentication.getName(), file, type))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all files", description = "Get all uploaded files for the authenticated user")
    public ResponseEntity<ApiResponse> getFiles(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Files retrieved successfully")
                .data(fileUploadService.getFiles(authentication.getName()))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Download a file", description = "Download a specific file by its ID")
    public void getFile(@PathVariable Long id, HttpServletResponse response) throws IOException {
        fileUploadService.getFile(id, response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a file", description = "Delete an uploaded file by its ID")
    public ResponseEntity<ApiResponse> deleteFile(Authentication authentication, @PathVariable Long id) {
        fileUploadService.deleteFile(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("File deleted successfully")
                .build());
    }
}
