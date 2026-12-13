package com.ttadak.study.implement;

import com.ttadak.material.implement.MaterialManager;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;

@Slf4j
@RequiredArgsConstructor
@Component
public class LastStudiedAtRecorder {

    private final MaterialManager materialManager;

    /**
     * 문장 기록을 커밋한 뒤 자료의 최근 학습 시각을 다른 트랜잭션에서 바꾼다. 문장 기록은 이미 남았으므로 DB 오류나 트랜잭션을 열고 커밋하는 오류가 나도
     * 실패를 넘기지 않고 경고로 남긴다. 다음 문장의 기록이 시각을 다시 바꾼다(ADR-0015).
     */
    public void record(Long materialId, LocalDateTime now) {
        try {
            materialManager.recordStudied(materialId, now);
        } catch (DataAccessException | TransactionException ex) {
            log.warn("[LastStudiedAtRecorder] 최근 학습 시각 갱신 실패 - materialId={}, now={}", materialId, now, ex);
        }
    }

}
