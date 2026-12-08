package com.ttadak.material.application;

import com.ttadak.material.implement.MaterialManager;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 1분마다 멈춘 글 뽑기를 정리한다. 서버가 다시 시작해 끊긴 글 뽑기도 여기서 잡힌다 (LOG-208 실패). */
@RequiredArgsConstructor
@Component
public class MaterialExtractionScheduler {

    private final MaterialManager materialManager;

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
    public void failStuckExtractions() {
        materialManager.failStuckExtractions(LocalDateTime.now());
    }

}
