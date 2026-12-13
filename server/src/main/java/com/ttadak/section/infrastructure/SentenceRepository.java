package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Sentence;
import com.ttadak.shared.entity.EntityStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SentenceRepository extends JpaRepository<Sentence, Long> {

    List<Sentence> findAllBySectionIdAndStatusOrderBySeq(Long sectionId, EntityStatus status);

    int countBySectionIdAndStatus(Long sectionId, EntityStatus status);

}
