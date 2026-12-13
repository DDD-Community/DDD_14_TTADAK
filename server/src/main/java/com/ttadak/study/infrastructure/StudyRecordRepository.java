package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.StudyRecord;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {

    @Query("""
        SELECT DISTINCT s.materialId
        FROM StudyRecord r, Section s
        WHERE r.sectionId = s.id
          AND s.materialId IN :materialIds
          AND r.status = :status
          AND s.status = :status
        """)
    List<Long> findMaterialIdsByMaterialIdInAndStatus(Collection<Long> materialIds, EntityStatus status);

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

    /** 회차의 학습 기록 행을 DB에서 지운다. 삭제 상태인지 보지 않는다. */
    @Modifying
    @Query("delete from StudyRecord sr where sr.sectionId in :sectionIds")
    int deleteBySectionIdIn(Collection<Long> sectionIds);

}
