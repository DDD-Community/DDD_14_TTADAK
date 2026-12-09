package com.ttadak.section.implement;

import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SourceTextReader {

    private final MaterialContentRepository materialContentRepository;

    /** 글 뽑기를 마친 자료에는 자료 본문이 있다. 없으면 고칠 버그라서 `DEFAULT_INTERNAL_ERROR`를 던진다. */
    public String find(Long materialId) {
        MaterialContent content = materialContentRepository.findByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=" + materialId)
            );

        return content.sourceText();
    }

}
