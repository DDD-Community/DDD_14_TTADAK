package com.ttadak.section.implement;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class SplitSourceReader {

    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;

    /** 글 뽑기를 마친 자료에는 자료 본문이 있다. 자료나 자료 본문이 없으면 고칠 버그라서 `DEFAULT_INTERNAL_ERROR`를 던진다. */
    @Transactional(readOnly = true)
    public SplitSource find(Long materialId) {
        Material material = materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 없음 - materialId=" + materialId)
            );
        MaterialContent content = materialContentRepository.findByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=" + materialId)
            );

        return new SplitSource(material.getTitle(), content.sourceText());
    }

}
