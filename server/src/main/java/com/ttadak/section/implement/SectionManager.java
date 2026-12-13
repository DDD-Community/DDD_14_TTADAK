package com.ttadak.section.implement;

import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionsConfirmedEvent;
import com.ttadak.section.infrastructure.SectionRepository;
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

}
