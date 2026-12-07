package com.ttadak.material.domain;

import static java.util.Objects.requireNonNull;

/**
 * Material의 source_files JSONB 컬럼에 저장하는 원본 파일 정보.
 */
public record SourceFile(
    int seq,
    String name,
    String type,
    long bytes
) {

    public SourceFile {
        requireNonNull(name, "name");
        requireNonNull(type, "type");
    }

    public static SourceFile of(int seq, String name, FileFormat format, long size) {
        return new SourceFile(seq, name, format.name(), size);
    }

}
