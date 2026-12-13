package com.ttadak.section.implement;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class SplitSourceReader {

    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;

    /**
     * 지운 자료면 빈 값을 돌려준다. 글 뽑기를 마친 자료에는 자료 본문이 있어, 지우지 않은 자료에 자료 본문이 없으면 고칠 버그라서 `DEFAULT_INTERNAL_ERROR`를 던진다.
     */
    @Transactional(readOnly = true)
    public Optional<SplitSource> find(Long materialId) {
        // 삭제는 자료와 자료 본문을 함께 지운다. 자료를 나중에 읽어야 두 조회 사이에 커밋된 삭제를 자료 본문이 없는 버그로 보지 않는다.
        Optional<MaterialContent> content = materialContentRepository.findByMaterialIdAndStatus(
            materialId,
            EntityStatus.ACTIVE
        );
        Optional<Material> material = materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE);
        if (material.isEmpty()) {
            return Optional.empty();
        }
        if (content.isEmpty()) {
            throw new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=" + materialId);
        }
        SplitSource splitSource = new SplitSource(material.get().getTitle(), content.get().sourceText());

        return Optional.of(splitSource);
    }

}
