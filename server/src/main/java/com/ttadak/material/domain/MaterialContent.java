package com.ttadak.material.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class MaterialContent extends BaseEntity {

    @Column(nullable = false, unique = true)
    private Long materialId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<FileText> content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_split")
    private List<DraftSection> draft;

    public static MaterialContent extract(Long materialId, List<FileText> content) {
        MaterialContent materialContent = new MaterialContent();

        materialContent.materialId = requireNonNull(materialId, "materialId");
        materialContent.content = List.copyOf(requireNonNull(content, "content"));

        return materialContent;
    }

}
