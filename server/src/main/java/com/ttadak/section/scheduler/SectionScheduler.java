package com.ttadak.section.scheduler;

import com.ttadak.section.implement.DraftManager;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// NOTE: 서버를 여러 대로 늘리면 같은 정리가 서버마다 돈다. 그때 ShedLock으로 한 서버에서만 돌게 바꾼다.
@RequiredArgsConstructor
@Component
public class SectionScheduler {

    private final DraftManager draftManager;

    // 1분마다 실행한다. 앞의 실행이 끝난 뒤 1분을 쉬고 다음을 실행한다.
    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
    public void failStuckSplits() {
        draftManager.failStuckSplits(LocalDateTime.now());
    }

}
