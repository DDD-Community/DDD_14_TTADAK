package com.ttadak.material.implement;

import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FileValidator {

    private static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    private static final int MAX_FILE_COUNT = 10;

    public void validateFiles(List<MaterialFile> files) {
        validateCount(files.size());
        for (MaterialFile file : files) {
            validateFormat(file.fileName());
            validateSize(file.size());
        }
        validateTotalSize(files);
    }

    private void validateCount(int count) {
        if (count > MAX_FILE_COUNT) {
            throw new CustomException(ErrorCode.MATERIAL_TOO_MANY_FILES);
        }
    }

    private void validateFormat(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0) {
            throw new CustomException(ErrorCode.MATERIAL_INVALID_FILE_TYPE);
        }
        String extension = fileName.substring(dotIndex + 1).toLowerCase();
        if (!"txt".equals(extension)) {
            throw new CustomException(ErrorCode.MATERIAL_INVALID_FILE_TYPE);
        }
    }

    private void validateSize(long size) {
        if (size > MAX_FILE_SIZE) {
            throw new CustomException(ErrorCode.MATERIAL_FILE_TOO_LARGE);
        }
    }

    private void validateTotalSize(List<MaterialFile> files) {
        long totalSize = files.stream().mapToLong(MaterialFile::size).sum();
        if (totalSize > MAX_FILE_SIZE) {
            throw new CustomException(ErrorCode.MATERIAL_FILE_TOO_LARGE);
        }
    }

}
