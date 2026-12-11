package com.ttadak.study.listener;

import com.ttadak.section.domain.SectionsDeletedEvent;
import com.ttadak.study.implement.StudyRecordManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** 회차의 삭제와 같은 트랜잭션에서 그 회차의 학습 기록과 문장 기록을 지운다. 실패하면 회차의 삭제도 되돌린다. */
@RequiredArgsConstructor
@Component
public class SectionsDeletedListener {

    private final StudyRecordManager studyRecordManager;

    @EventListener
    public void deleteStudyRecords(SectionsDeletedEvent event) {
        studyRecordManager.delete(event.sectionIds(), event.deletedAt());
    }

}
