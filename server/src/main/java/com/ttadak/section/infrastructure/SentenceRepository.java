package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Sentence;
import com.ttadak.shared.entity.EntityStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SentenceRepository extends JpaRepository<Sentence, Long> {

    List<Sentence> findAllBySectionIdAndStatusOrderBySeq(Long sectionId, EntityStatus status);

    int countBySectionIdAndStatus(Long sectionId, EntityStatus status);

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

    /** 회차의 문장 행을 DB에서 지운다. 삭제 상태인지 보지 않는다. */
    @Modifying
    @Query("delete from Sentence s where s.sectionId in :sectionIds")
    int deleteBySectionIdIn(Collection<Long> sectionIds);

}
