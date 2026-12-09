package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.Material;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MaterialReaderTest {

    private final MaterialReader materialReader;
    private final MaterialRepository materialRepository;

    @Test
    void 회원이_자기_자료를_찾으면_그_자료를_돌려준다() {
        materialRepository.save(
            MaterialFixture.material()
                .memberId(1L)
                .title("다른 자료")
                .create()
        );
        Material mine = materialRepository.save(
            MaterialFixture.material()
                .memberId(1L)
                .title("한국사 핵심정리")
                .create()
        );

        Material found = materialReader.findOfMember(1L, mine.getId());

        assertThat(found.getId()).isEqualTo(mine.getId());
        assertThat(found.getTitle()).isEqualTo("한국사 핵심정리");
    }

    @Covers("92:AC-6")
    @Test
    void 다른_회원의_자료를_찾으면_자료가_없는_것으로_거절된다() {
        Material others = materialRepository.save(
            MaterialFixture.material()
                .memberId(2L)
                .create()
        );

        assertThatThrownBy(() -> materialReader.findOfMember(1L, others.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
    }

    @Covers("92:AC-6")
    @Test
    void 삭제된_자기_자료를_찾으면_자료가_없는_것으로_거절된다() {
        Material deleted = MaterialFixture.material()
            .memberId(1L)
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 9, 10, 0));
        materialRepository.save(deleted);

        assertThatThrownBy(() -> materialReader.findOfMember(1L, deleted.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
    }

}
