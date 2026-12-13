package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class FileValidator {

    private static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    private static final int MAX_FILE_COUNT = 10;
    // 지금 받는 형식. 형식을 더할 때 그 형식의 FileTextExtractor와 함께 더한다
    private static final Set<FileFormat> SUPPORTED_FORMATS = Set
        .of(FileFormat.TXT, FileFormat.MD, FileFormat.DOCX, FileFormat.PDF);

    /** 파일의 크기는 0 이상이라, 합계가 20MB 이하이면 파일 하나도 20MB 이하다. */
    public void validateFiles(List<MaterialFile> files) {
        validateCount(files.size());
        validateTotalSize(files);
        files.forEach(file -> validateFormat(file.fileName()));
    }

    private void validateCount(int count) {
        if (count > MAX_FILE_COUNT) {
            throw new CustomException(ErrorCode.MATERIAL_TOO_MANY_FILES);
        }
    }

    private void validateFormat(String fileName) {
        boolean supported = FileFormat.fromFileName(fileName).filter(SUPPORTED_FORMATS::contains).isPresent();
        if (!supported) {
            throw new CustomException(ErrorCode.MATERIAL_INVALID_FILE_TYPE);
        }
    }

    private void validateTotalSize(List<MaterialFile> files) {
        long totalSize = files.stream().mapToLong(MaterialFile::size).sum();
        if (totalSize > MAX_FILE_SIZE) {
            throw new CustomException(ErrorCode.MATERIAL_FILE_TOO_LARGE);
        }
    }

}
