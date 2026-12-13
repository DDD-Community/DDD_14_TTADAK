package com.ttadak.material.scheduler;

import com.ttadak.material.implement.MaterialManager;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 매일 자정(KST)에 삭제 상태로 보관 기간이 지난 자료를 DB에서 지운다. */
@RequiredArgsConstructor
@Component
public class MaterialPurgeScheduler {

    private final MaterialManager materialManager;

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Seoul")
    public void purgeDeletedMaterials() {
        materialManager.purgeDeleted(LocalDateTime.now());
    }

}
