package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {

    Optional<StudyRecord> findByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    Optional<StudyRecord> findByMemberIdAndSectionIdAndActivityAndInProgressTrueAndStatus(
        Long memberId,
        Long sectionId,
        Activity activity,
        EntityStatus status
    );

}
