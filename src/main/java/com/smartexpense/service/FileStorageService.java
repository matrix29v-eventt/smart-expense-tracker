package com.smartexpense.service;

import com.smartexpense.dto.FileUploadResponse;
import com.smartexpense.entity.FileUpload;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileStorageService {

    FileUploadResponse storeFile(MultipartFile file, String email, FileUpload.FileType type);

    FileUpload getFile(Long fileId);

    List<FileUploadResponse> getFilesByUser(String email);

    void deleteFile(Long fileId);
}
