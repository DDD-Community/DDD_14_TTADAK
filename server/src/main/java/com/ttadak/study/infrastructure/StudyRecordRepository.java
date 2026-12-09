package com.ttadak.study.infrastructure;

import com.ttadak.study.domain.StudyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {

}
