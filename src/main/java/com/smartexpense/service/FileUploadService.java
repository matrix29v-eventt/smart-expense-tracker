package com.smartexpense.service;

import com.smartexpense.dto.FileUploadResponse;
import com.smartexpense.entity.FileUpload;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface FileUploadService {

    FileUploadResponse uploadFile(String email, MultipartFile file, FileUpload.FileType type);

    List<FileUploadResponse> getFiles(String email);

    void getFile(Long id, HttpServletResponse response) throws IOException;

    void deleteFile(String email, Long id);
}