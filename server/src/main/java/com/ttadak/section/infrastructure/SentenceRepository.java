package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Sentence;
import com.ttadak.shared.entity.EntityStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SentenceRepository extends JpaRepository<Sentence, Long> {

    @Modifying
    @Query("""
        update Sentence s
        set s.status = com.ttadak.shared.entity.EntityStatus.DELETED,
            s.deletedAt = :deletedAt,
            s.updatedAt = :deletedAt
        where s.sectionId in :sectionIds
            and s.status = :status
        """)
    int softDeleteBySectionIdInAndStatus(Collection<Long> sectionIds, EntityStatus status, LocalDateTime deletedAt);

}
