package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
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

        Material found = materialReader.find(1L, mine.getId());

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

        assertThatThrownBy(() -> materialReader.find(1L, others.getId()))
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

        assertThatThrownBy(() -> materialReader.find(1L, deleted.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
    }

    @Covers("85:AC-1")
    @Test
    void 회원이_DRAFT인_자기_자료를_초안_상태로_찾으면_그_자료를_돌려준다() {
        Material mine = materialRepository.save(
            MaterialFixture.material()
                .memberId(1L)
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );

        Material found = materialReader.findDraft(1L, mine.getId());

        assertThat(found.getId()).isEqualTo(mine.getId());
    }

    @Covers("85:AC-2")
    @Test
    void DRAFT가_아닌_자기_자료를_초안_상태로_찾으면_초안이_아직_없다며_거절된다() {
        Material mine = materialRepository.save(
            MaterialFixture.material()
                .memberId(1L)
                .processingStatus(ProcessingStatus.FAILED)
                .failureReason(FailureReason.SPLIT_FAILED)
                .create()
        );

        assertThatThrownBy(() -> materialReader.findDraft(1L, mine.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MATERIAL_DRAFT_NOT_READY);
    }

    @Covers("93:AC-1")
    @Test
    void 회원이_CONFIRMED인_자기_자료를_확정_상태로_찾으면_그_자료를_돌려준다() {
        Material mine = materialRepository.save(
            MaterialFixture.material()
                .memberId(1L)
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create()
        );

        Material found = materialReader.findConfirmed(1L, mine.getId());

        assertThat(found.getId()).isEqualTo(mine.getId());
    }

    @Covers("93:AC-2")
    @Test
    void CONFIRMED가_아닌_자기_자료를_확정_상태로_찾으면_아직_확정하지_않았다며_거절된다() {
        Material mine = materialRepository.save(
            MaterialFixture.material()
                .memberId(1L)
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );

        assertThatThrownBy(() -> materialReader.findConfirmed(1L, mine.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MATERIAL_NOT_CONFIRMED);
    }

}
