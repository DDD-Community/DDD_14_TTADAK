package com.ttadak.section.application;

import com.ttadak.material.domain.Material;
import com.ttadak.material.implement.MaterialReader;
import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.implement.DraftMaker;
import com.ttadak.section.implement.DraftManager;
import com.ttadak.section.implement.DraftReader;
import com.ttadak.section.implement.SourceTextReader;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class SectionService {

    private final SourceTextReader sourceTextReader;
    private final DraftMaker draftMaker;
    private final DraftManager draftManager;
    private final MaterialReader materialReader;
    private final DraftReader draftReader;

    /** AI의 응답을 기다리므로 트랜잭션을 열지 않는다. 원문 읽기와 결과 저장은 각자의 트랜잭션에서 한다. */
    public void splitDraft(Long materialId) {
        String sourceText = sourceTextReader.find(materialId);
        Optional<Draft> draft = draftMaker.make(sourceText);

        // 나누기 요청이 두 번 실패했거나, 나눈 결과가 결과 검사에 걸렸다.
        if (draft.isEmpty()) {
            draftManager.fail(materialId);
            return;
        }
        // 결과 검사를 통과한 초안이다.
        draftManager.complete(materialId, draft.get());
    }

    public MaterialDraft findDraft(Long memberId, Long materialId) {
        Material material = materialReader.findOfMember(memberId, materialId);
        material.validateDraft();

        Draft draft = draftReader.find(materialId);

        return MaterialDraft.of(material, draft);
    }

}
