package com.ttadak.material.fixture;

import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.MaterialContent;
import java.util.List;

public final class MaterialContentFixture {

    private Long materialId = 1L;
    private List<FileText> content = List.of(new FileText(1, "구석기 시대 사람들은 뗀석기를 쓰며..."));

    private MaterialContentFixture() {
    }

    public static MaterialContentFixture materialContent() {
        return new MaterialContentFixture();
    }

    public MaterialContentFixture materialId(Long materialId) {
        this.materialId = materialId;
        return this;
    }

    public MaterialContentFixture content(List<FileText> content) {
        this.content = content;
        return this;
    }

    public MaterialContent create() {
        return MaterialContent.extract(materialId, content);
    }

}
