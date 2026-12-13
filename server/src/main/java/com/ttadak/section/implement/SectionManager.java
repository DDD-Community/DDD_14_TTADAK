package com.ttadak.section.implement;

import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionsConfirmedEvent;
import com.ttadak.section.domain.SectionsDeletedEvent;
import com.ttadak.section.domain.SectionsPurgedEvent;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.entity.EntityStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class SectionManager {

    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;
    private final ApplicationEventPublisher eventPublisher;

    /** 회원이 조정한 회차로 초안을 만들어 확정하고, 회차를 저장하고 확정 이벤트를 낸다. 초안이 회차의 규칙을 어기면 저장하지 않는다. */
    @Transactional
    public List<Section> confirm(Long materialId, List<AdjustedSection> adjustedSections) {
        List<DraftSection> draftSections = adjustedSections.stream()
            .map(AdjustedSection::toDraftSection)
            .toList();
        Draft adjustedDraft = Draft.of(draftSections);
        List<Section> sections = adjustedDraft.confirm(materialId);

        List<Section> savedSections = sectionRepository.saveAll(sections);
        eventPublisher.publishEvent(new SectionsConfirmedEvent(materialId));
        log.info("[SectionManager] 회차 확정 - materialId={}, sectionCount={}", materialId, savedSections.size());

        return savedSections;
    }

    /** 자료의 회차와 그 회차의 문장을 삭제 상태로 바꾸고 회차 삭제 이벤트를 낸다. 지울 회차가 없으면 이벤트를 내지 않는다. */
    @Transactional
    public void delete(Long materialId, LocalDateTime deletedAt) {
        List<Long> sectionIds = sectionRepository.findIdsByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE);
        if (sectionIds.isEmpty()) {
            return;
        }

        sentenceRepository.softDeleteBySectionIdInAndStatus(sectionIds, EntityStatus.ACTIVE, deletedAt);
        sectionRepository.softDeleteByIdInAndStatus(sectionIds, EntityStatus.ACTIVE, deletedAt);
        eventPublisher.publishEvent(new SectionsDeletedEvent(sectionIds, deletedAt));
        log.info("[SectionManager] 회차 삭제 - materialId={}, sectionCount={}", materialId, sectionIds.size());
    }

    /** 자료들의 회차와 그 회차의 문장의 행을 DB에서 지우고 회차 정리 이벤트를 낸다. 지울 회차가 없으면 이벤트를 내지 않는다. */
    @Transactional
    public void purge(List<Long> materialIds) {
        List<Long> sectionIds = sectionRepository.findIdsByMaterialIdIn(materialIds);
        if (sectionIds.isEmpty()) {
            return;
        }

        sentenceRepository.deleteBySectionIdIn(sectionIds);
        sectionRepository.deleteByIdIn(sectionIds);
        eventPublisher.publishEvent(new SectionsPurgedEvent(sectionIds));
        log.info("[SectionManager] 회차 정리 - sectionCount={}", sectionIds.size());
    }

}
