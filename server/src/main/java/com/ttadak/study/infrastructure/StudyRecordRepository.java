package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.StudyRecord;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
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

}
