package com.ttadak.section.implement;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.entity.EntityStatus;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class SentenceManager {

    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;

    /** 자료의 회차마다 글을 문장으로 나눠 저장한다. 한 회차라도 문장 만들기가 실패하면 저장하지 않는다. */
    @Transactional
    public void confirm(Long materialId) {
        List<Section> sections = sectionRepository.findAllByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE);

        List<Sentence> sentences = new ArrayList<>();
        for (Section section : sections) {
            List<Sentence> sectionSentences = section.splitSentences();
            sentences.addAll(sectionSentences);
        }

        sentenceRepository.saveAll(sentences);
        log.info("[SentenceManager] 문장 만들기 - materialId={}, sentenceCount={}", materialId, sentences.size());
    }

}
