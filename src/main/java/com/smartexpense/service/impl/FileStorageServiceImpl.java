package com.smartexpense.service.impl;

import com.smartexpense.dto.FileUploadResponse;
import com.smartexpense.entity.FileUpload;
import com.smartexpense.entity.User;
import com.smartexpense.exception.BadRequestException;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.FileUploadMapper;
import com.smartexpense.repository.FileUploadRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final FileUploadRepository fileUploadRepository;
    private final UserRepository userRepository;
    private final FileUploadMapper fileUploadMapper;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    @Transactional
    public FileUploadResponse storeFile(MultipartFile file, String email, FileUpload.FileType type) {
        log.info("Storing file for user: {}", email);
        User user = findUserByEmail(email);
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "_" + originalFileName;
        try {
            Path targetLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(targetLocation);
            Path filePath = targetLocation.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            FileUpload fileUpload = FileUpload.builder()
                    .fileName(fileName)
                    .originalFileName(originalFileName)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .filePath(filePath.toString())
                    .type(type)
                    .user(user)
                    .build();
            fileUpload = fileUploadRepository.save(fileUpload);
            log.info("File stored successfully with id: {}", fileUpload.getId());
            return fileUploadMapper.toFileUploadResponse(fileUpload);
        } catch (IOException e) {
            throw new BadRequestException("Could not store file: " + originalFileName);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FileUpload getFile(Long fileId) {
        log.info("Fetching file with id: {}", fileId);
        return fileUploadRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + fileId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileUploadResponse> getFilesByUser(String email) {
        log.info("Fetching files for user: {}", email);
        User user = findUserByEmail(email);
        return fileUploadRepository.findByUserId(user.getId()).stream()
                .map(fileUploadMapper::toFileUploadResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteFile(Long fileId) {
        log.info("Deleting file with id: {}", fileId);
        FileUpload fileUpload = fileUploadRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + fileId));
        try {
            Path filePath = Paths.get(fileUpload.getFilePath());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Error deleting physical file: {}", e.getMessage());
        }
        fileUploadRepository.deleteById(fileId);
        log.info("File deleted successfully with id: {}", fileId);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
