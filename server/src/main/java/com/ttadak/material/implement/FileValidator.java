package com.ttadak.material.implement;

import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FileValidator {

    private static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    private static final int MAX_FILE_COUNT = 10;
    private static final int SIGNATURE_CHECK_SIZE = 8 * 1024;

    public void validateFiles(List<MaterialFile> files) {
        validateCount(files.size());
        for (MaterialFile file : files) {
            validateEmpty(file);
            validateFormat(file.fileName());
            validateSize(file.size());
        }
        validateTotalSize(files);
    }

    public void validateSignatures(List<MaterialFile> files) {
        for (MaterialFile file : files) {
            validateTxtSignature(file.content());
        }
    }

    private void validateCount(int count) {
        if (count > MAX_FILE_COUNT) {
            throw new CustomException(ErrorCode.MATERIAL_TOO_MANY_FILES);
        }
    }

    private void validateEmpty(MaterialFile file) {
        if (file.size() == 0) {
            throw new CustomException(ErrorCode.MATERIAL_EMPTY_FILE);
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

    private void validateTxtSignature(byte[] content) {
        int checkLength = Math.min(content.length, SIGNATURE_CHECK_SIZE);
        for (int i = 0; i < checkLength; i++) {
            if (content[i] == 0x00) {
                throw new CustomException(ErrorCode.MATERIAL_INVALID_SIGNATURE);
            }
        }
    }

}
