package com.ttadak.study.listener;

import com.ttadak.section.domain.SectionsPurgedEvent;
import com.ttadak.study.implement.StudyRecordManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** 회차의 정리와 같은 트랜잭션에서 그 회차의 학습 기록과 문장 기록의 행을 지운다. 실패하면 회차의 정리도 되돌린다. */
@RequiredArgsConstructor
@Component
public class SectionsPurgedListener {

    private final StudyRecordManager studyRecordManager;

    @EventListener
    public void purgeStudyRecords(SectionsPurgedEvent event) {
        studyRecordManager.purge(event.sectionIds());
    }

}
