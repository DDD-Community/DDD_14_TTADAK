package com.ttadak.section.implement;

import com.ttadak.material.domain.DraftSection;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.ResplitStartedEvent;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 다시 나누기를 시작하고, 회차 나누기의 결과를 자료에 남기고, 자료를 확정한다. 같은 자료의 확정과 다시 나누기는 자료를 잠가 읽어 차례로 처리한다. 나누기는 글 뽑기가 커밋된 뒤에 시작하므로 자료와 자료
 * 본문은 언제나 있다. 없으면 고칠 버그라서
 * `DEFAULT_INTERNAL_ERROR`를 던진다.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class DraftManager {

    private static final Duration STUCK_TIMEOUT = Duration.ofMinutes(5);
    private static final List<ProcessingStatus> MAKING_DRAFT_STATUSES = List.of(
        ProcessingStatus.SPLITTING,
        ProcessingStatus.REFINING
    );

    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final ApplicationEventPublisher eventPublisher;

    /** 회원의 자료를 AUTO이면 SPLITTING, NONE이면 REFINING으로 바꾸고 다시 나누기 이벤트를 낸다. 회원의 자료가 아니면 `DEFAULT_NOT_FOUND`다. */
    @Transactional
    public Material startResplit(Long memberId, Long materialId, SplitMethod splitMethod) {
        Material material = materialRepository
            .findWithLockByIdAndMemberIdAndStatus(materialId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));

        switch (splitMethod) {
            case AUTO -> material.resplit();
            case NONE -> material.refine();
        }
        eventPublisher.publishEvent(new ResplitStartedEvent(materialId, splitMethod));
        log.info("[DraftManager] 다시 나누기 시작 - materialId={}, splitMethod={}", materialId, splitMethod);

        return material;
    }

    /** 회원의 자료를 CONFIRMED로 바꾼다. 초안은 그대로 둔다. 회원의 자료가 아니면 `DEFAULT_NOT_FOUND`다. */
    @Transactional
    public Material confirm(Long memberId, Long materialId) {
        Material material = materialRepository
            .findWithLockByIdAndMemberIdAndStatus(materialId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));

        material.confirm();

        return material;
    }

    @Transactional
    public void complete(Long materialId, Draft draft) {
        Material material = materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 없음 - materialId=" + materialId)
            );
        MaterialContent content = materialContentRepository.findByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=" + materialId)
            );

        List<DraftSection> materialDraft = toMaterialDraft(draft);

        material.completeSplitting(content, materialDraft);
    }

    @Transactional
    public void fail(Long materialId) {
        Material material = materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 없음 - materialId=" + materialId)
            );
        MaterialContent content = materialContentRepository.findByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE)
            .orElseThrow(
                () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=" + materialId)
            );

        material.failSplitting(content);
        log.error("[DraftManager] 회차 나누기 실패 - materialId={}", materialId);
    }

    /** SPLITTING이나 REFINING이 된 지 5분이 넘은 자료의 회차 나누기를 실패시킨다. 그 처리 상태가 된 시각은 자료가 바뀐 시각으로 센다. */
    @Transactional
    public void failStuckSplits(LocalDateTime now) {
        List<Material> stuckMaterials = materialRepository.findAllByProcessingStatusInAndUpdatedAtBeforeAndStatus(
            MAKING_DRAFT_STATUSES,
            now.minus(STUCK_TIMEOUT),
            EntityStatus.ACTIVE
        );

        for (Material material : stuckMaterials) {
            Long materialId = material.getId();
            MaterialContent content = materialContentRepository
                .findByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE)
                .orElseThrow(
                    () -> new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=" + materialId)
                );

            material.failSplitting(content);
            log.error("[DraftManager] 멈춘 회차 나누기 실패 처리 - materialId={}", materialId);
        }
    }

    private static List<DraftSection> toMaterialDraft(Draft draft) {
        return draft.sections()
            .stream()
            .map(section -> new DraftSection(section.title(), section.keywords(), section.content()))
            .toList();
    }

}
