package com.ttadak.study.infrastructure;

import com.ttadak.study.domain.SentenceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SentenceRecordRepository extends JpaRepository<SentenceRecord, Long> {

}
