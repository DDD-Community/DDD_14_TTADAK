package com.ttadak.section.implement;

import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** DRAFT인 자료에는 자료 본문과 초안이 있다. 없으면 고칠 버그라서 `DEFAULT_INTERNAL_ERROR`를 던진다. */
@RequiredArgsConstructor
@Component
public class DraftReader {

    private final MaterialContentRepository materialContentRepository;

    public Draft find(Long materialId) {
        MaterialContent content = materialContentRepository.findByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=" + materialId)
            );
        if (content.getDraft() == null) {
            throw new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "초안 없음 - materialId=" + materialId);
        }

        List<DraftSection> sections = content.getDraft()
            .stream()
            .map(section -> new DraftSection(section.title(), section.keywords(), section.text()))
            .toList();

        return Draft.of(sections);
    }

}
