package com.smartexpense.service.impl;

import com.smartexpense.dto.FileUploadResponse;
import com.smartexpense.entity.FileUpload;
import com.smartexpense.entity.User;
import com.smartexpense.exception.BadRequestException;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.FileUploadMapper;
import com.smartexpense.repository.FileUploadRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.FileUploadService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
public class FileUploadServiceImpl implements FileUploadService {

    private final FileUploadRepository fileUploadRepository;
    private final UserRepository userRepository;
    private final FileUploadMapper fileUploadMapper;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    @Transactional
    public FileUploadResponse uploadFile(String email, MultipartFile file, FileUpload.FileType type) {
        log.info("Uploading file for user: {}", email);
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
            log.info("File uploaded successfully with id: {}", fileUpload.getId());
            return fileUploadMapper.toFileUploadResponse(fileUpload);
        } catch (IOException e) {
            throw new BadRequestException("Could not store file: " + originalFileName);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileUploadResponse> getFiles(String email) {
        log.info("Fetching files for user: {}", email);
        User user = findUserByEmail(email);
        return fileUploadRepository.findByUserId(user.getId()).stream()
                .map(fileUploadMapper::toFileUploadResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public void getFile(Long id, HttpServletResponse response) throws IOException {
        log.info("Downloading file with id: {}", id);
        FileUpload fileUpload = fileUploadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + id));
        Path filePath = Paths.get(fileUpload.getFilePath());
        if (!Files.exists(filePath)) {
            throw new ResourceNotFoundException("File not found on disk");
        }
        response.setContentType(fileUpload.getContentType());
        String encodedFileName = URLEncoder.encode(fileUpload.getOriginalFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");
        response.setContentLengthLong(fileUpload.getSize());
        Files.copy(filePath, response.getOutputStream());
        response.getOutputStream().flush();
    }

    @Override
    @Transactional
    public void deleteFile(String email, Long id) {
        log.info("Deleting file {} for user: {}", id, email);
        User user = findUserByEmail(email);
        FileUpload fileUpload = fileUploadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + id));
        if (!fileUpload.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("File does not belong to user");
        }
        try {
            Path filePath = Paths.get(fileUpload.getFilePath());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Error deleting physical file: {}", e.getMessage());
        }
        fileUploadRepository.deleteById(id);
        log.info("File deleted successfully with id: {}", id);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}