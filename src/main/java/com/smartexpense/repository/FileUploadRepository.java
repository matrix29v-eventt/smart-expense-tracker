package com.smartexpense.repository;

import com.smartexpense.entity.FileUpload;
import com.smartexpense.entity.FileUpload.FileType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileUploadRepository extends JpaRepository<FileUpload, Long> {

    List<FileUpload> findByUserId(Long userId);

    List<FileUpload> findByUserIdAndType(Long userId, FileType type);
}
