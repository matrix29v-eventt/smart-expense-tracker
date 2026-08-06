package com.smartexpense.mapper;

import com.smartexpense.dto.FileUploadResponse;
import com.smartexpense.entity.FileUpload;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FileUploadMapper {

    FileUploadResponse toFileUploadResponse(FileUpload fileUpload);

    List<FileUploadResponse> toFileUploadResponseList(List<FileUpload> fileUploads);
}
