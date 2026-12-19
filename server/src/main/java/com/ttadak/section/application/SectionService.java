package com.ttadak.section.application;

import com.ttadak.material.domain.Material;
import com.ttadak.material.implement.MaterialReader;
import com.ttadak.section.application.dto.ConfirmDraft;
import com.ttadak.section.application.dto.ConfirmedMaterial;
import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.application.dto.MaterialSections;
import com.ttadak.section.application.dto.ResplitDraft;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sections;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.domain.TypingSectionIds;
import com.ttadak.section.implement.AdjustedSection;
import com.ttadak.section.implement.DraftMaker;
import com.ttadak.section.implement.DraftManager;
import com.ttadak.section.implement.DraftReader;
import com.ttadak.section.implement.SectionManager;
import com.ttadak.section.implement.SectionReader;
import com.ttadak.section.implement.SplitSource;
import com.ttadak.section.implement.SplitSourceReader;
import com.ttadak.study.implement.StudyReader;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class SectionService {

    private final SplitSourceReader splitSourceReader;
    private final DraftMaker draftMaker;
    private final DraftManager draftManager;
    private final SectionManager sectionManager;
    private final MaterialReader materialReader;
    private final DraftReader draftReader;
    private final SectionReader sectionReader;
    private final StudyReader studyReader;

    /** 자료를 SPLITTING이나 REFINING으로 바꾸고 바로 돌려준다. 초안은 커밋 뒤에 요청과 따로 만든다. */
    public Material resplit(Long memberId, ResplitDraft resplitDraft) {
        return draftManager.startResplit(memberId, resplitDraft.materialId(), resplitDraft.splitMethod());
    }

    /** AI의 응답을 기다리므로 트랜잭션을 열지 않는다. 원문 읽기와 결과 저장은 각자의 트랜잭션에서 한다. */
    public void splitDraft(Long materialId, SplitMethod splitMethod, LocalDateTime requestedAt) {
        // 결과를 버릴 나누기는 AI에 요청하지 않는다.
        if (Material.isSplitExpired(requestedAt, LocalDateTime.now())) {
            log.info("[SectionService] 시간을 넘긴 회차 나누기 시작하지 않음 - materialId={}", materialId);
            return;
        }
        Optional<SplitSource> foundSplitSource = splitSourceReader.find(materialId);

        // 지운 자료의 회차 나누기는 시작하지 않는다.
        if (foundSplitSource.isEmpty()) {
            return;
        }
        SplitSource splitSource = foundSplitSource.get();

        // 나누지 않으면 AI가 실패해도 1회차를 대신 만들어, 언제나 초안이 있다.
        if (splitMethod == SplitMethod.NONE) {
            Draft draft = draftMaker.makeRefined(splitSource);
            draftManager.complete(materialId, draft, requestedAt);
            return;
        }

        Optional<Draft> draft = draftMaker.make(splitSource.sourceText());

        // 두 번의 요청에서 결과 검사를 통과한 초안이 없다.
        if (draft.isEmpty()) {
            draftManager.fail(materialId, requestedAt);
            return;
        }
        // 결과 검사를 통과한 초안이다.
        draftManager.complete(materialId, draft.get(), requestedAt);
    }

    /** 자료의 확정과 회차의 저장을 함께 한다. 확정 이벤트를 받는 쪽이 실패해도 함께 되돌린다. */
    @Transactional
    public ConfirmedMaterial confirm(Long memberId, ConfirmDraft confirmDraft) {
        Long materialId = confirmDraft.materialId();
        Material material = draftManager.confirm(memberId, materialId);

        List<AdjustedSection> adjustedSections = confirmDraft.toAdjustedSections();
        List<Section> sections = sectionManager.confirm(materialId, adjustedSections);

        return ConfirmedMaterial.of(material, sections);
    }

    public MaterialDraft findDraft(Long memberId, Long materialId) {
        Material material = materialReader.findDraft(memberId, materialId);

        Draft draft = draftReader.find(materialId);

        return MaterialDraft.of(material, draft);
    }

    public MaterialSections findSections(Long memberId, Long materialId) {
        Material material = materialReader.findConfirmed(memberId, materialId);

        Sections sections = sectionReader.findAll(materialId);

        TypingSectionIds typingSectionIds = studyReader.findTypingSectionIds(sections.sectionIds());

        return MaterialSections.of(material, sections, typingSectionIds);
    }

}
