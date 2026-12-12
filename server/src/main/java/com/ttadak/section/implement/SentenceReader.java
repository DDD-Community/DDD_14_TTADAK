package com.ttadak.section.implement;

import com.ttadak.section.domain.Sentence;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.entity.EntityStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SentenceReader {

    private final SentenceRepository sentenceRepository;

    /** 회차의 문장을 순번의 순서로 읽는다. */
    public List<Sentence> findAll(Long sectionId) {
        return sentenceRepository.findAllBySectionIdAndStatusOrderBySeq(sectionId, EntityStatus.ACTIVE);
    }

}
