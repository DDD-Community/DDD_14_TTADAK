package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.StudyRecord;
import java.time.LocalDateTime;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {

    @Modifying
    @Query("""
        update StudyRecord sr
        set sr.status = com.ttadak.shared.entity.EntityStatus.DELETED,
            sr.deletedAt = :deletedAt,
            sr.updatedAt = :deletedAt
        where sr.sectionId in :sectionIds
            and sr.status = :status
        """)
    int softDeleteBySectionIdInAndStatus(Collection<Long> sectionIds, EntityStatus status, LocalDateTime deletedAt);

}
