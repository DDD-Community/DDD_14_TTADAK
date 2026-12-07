package com.ttadak.material.application.dto;

import com.ttadak.material.implement.MaterialFile;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

/**
 * @param title
 *            자료 이름. null이면 서버가 파일 이름으로 만든다
 */
@Builder(access = AccessLevel.PRIVATE)
public record NewMaterial(
    String title,
    List<NewMaterialFile> files
) {

    public static NewMaterial of(String title, List<NewMaterialFile> files) {
        return NewMaterial.builder()
            .title(title)
            .files(List.copyOf(files))
            .build();
    }

    public List<MaterialFile> toMaterialFiles() {
        return files.stream()
            .map(NewMaterialFile::toMaterialFile)
            .toList();
    }

}
