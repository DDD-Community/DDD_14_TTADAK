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
import com.ttadak.shared.page.OffsetLimit;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class MaterialReaderTest {

    private final MaterialReader materialReader;
    private final MaterialRepository materialRepository;
    private final JdbcTemplate jdbcTemplate;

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

    @Covers("172:AC-1")
    @Test
    void 최근_학습_순으로_찾으면_최근_학습_시각이_늦은_자료가_먼저이고_학습한_적이_없는_자료는_넣은_시각으로_견준다() {
        save(
            MaterialFixture.material()
                .title("고려사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .lastStudiedAt(LocalDateTime.of(2026, 12, 10, 10, 0))
                .create(),
            LocalDateTime.of(2026, 12, 1, 9, 0)
        );
        save(
            MaterialFixture.material()
                .title("조선사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create(),
            LocalDateTime.of(2026, 12, 10, 12, 0)
        );
        save(
            MaterialFixture.material()
                .title("삼국사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .lastStudiedAt(LocalDateTime.of(2026, 12, 11, 9, 0))
                .create(),
            LocalDateTime.of(2026, 12, 2, 9, 0)
        );

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.RECENTLY_STUDIED, OffsetLimit.of(1, 20));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactly("삼국사", "조선사", "고려사");
    }

    @Covers("172:AC-2")
    @Test
    void 최근_추가_순으로_찾으면_최근_학습_시각과_관계없이_넣은_시각이_늦은_자료가_먼저다() {
        save(
            MaterialFixture.material()
                .title("고려사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .lastStudiedAt(LocalDateTime.of(2026, 12, 11, 9, 0))
                .create(),
            LocalDateTime.of(2026, 12, 1, 9, 0)
        );
        save(
            MaterialFixture.material()
                .title("조선사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create(),
            LocalDateTime.of(2026, 12, 10, 12, 0)
        );

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.RECENTLY_ADDED, OffsetLimit.of(1, 20));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactly("조선사", "고려사");
    }

    @Covers("172:AC-3")
    @Test
    void 이름_순으로_찾으면_자료_이름의_오름차순이다() {
        save(
            MaterialFixture.material()
                .title("조선사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create(),
            LocalDateTime.of(2026, 12, 1, 9, 0)
        );
        save(
            MaterialFixture.material()
                .title("고려사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create(),
            LocalDateTime.of(2026, 12, 2, 9, 0)
        );
        save(
            MaterialFixture.material()
                .title("삼국사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create(),
            LocalDateTime.of(2026, 12, 3, 9, 0)
        );

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.TITLE, OffsetLimit.of(1, 20));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactly("고려사", "삼국사", "조선사");
    }

    @Covers({"291:AC-1", "291:AC-2", "291:AC-3", "291:AC-4"})
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', textBlock = """
        가방,하늘,한국사,가나다라,세포의 구조 | 가나다라,가방,세포의 구조,하늘,한국사
        10주차,2주차,1주차                    | 1주차,2주차,10주차
        Java,가방,1주차                       | 1주차,가방,Java
        Zoo,apple,Java                        | apple,Java,Zoo
        """)
    void 이름_순은_숫자_한글_영문의_차례이고_이름_속_숫자는_크기순이다(String savedTitles, String sortedTitles) {
        saveConfirmedMaterials(savedTitles.split(","));

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.TITLE, OffsetLimit.of(1, 20));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactly(sortedTitles.split(","));
    }

    @Covers("291:AC-5")
    @Test
    void 이름_순의_페이지를_이어서_찾으면_모든_자료를_차례대로_한_번씩_찾는다() {
        saveConfirmedMaterials("Java", "10주차", "하늘", "apple", "2주차", "가나다라", "가방");

        MaterialSlice first = materialReader.findAll(1L, MaterialSort.TITLE, OffsetLimit.of(1, 3));
        MaterialSlice second = materialReader.findAll(1L, MaterialSort.TITLE, OffsetLimit.of(2, 3));
        MaterialSlice third = materialReader.findAll(1L, MaterialSort.TITLE, OffsetLimit.of(3, 3));

        assertThat(Stream.of(first, second, third).flatMap(slice -> slice.materials().stream()))
            .extracting(Material::getTitle)
            .containsExactly("2주차", "10주차", "가나다라", "가방", "하늘", "apple", "Java");
        assertThat(third.hasNext()).isFalse();
    }

    @Covers("172:AC-4")
    @ParameterizedTest(name = "{0}")
    @EnumSource(MaterialSort.class)
    void 정렬의_값이_같은_자료는_나중에_넣은_자료가_먼저다(MaterialSort sort) {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 9, 0);
        Material first = save(
            MaterialFixture.material()
                .title("한국사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create(),
            createdAt
        );
        Material second = save(
            MaterialFixture.material()
                .title("한국사")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create(),
            createdAt
        );

        MaterialSlice slice = materialReader.findAll(1L, sort, OffsetLimit.of(1, 20));

        assertThat(slice.materials())
            .extracting(Material::getId)
            .containsExactly(second.getId(), first.getId());
    }

    @Covers("172:AC-5")
    @Test
    void 글을_뽑는_중이거나_글_뽑기에_실패한_자료는_목록에_없고_회차_나누기에_실패한_자료는_있다() {
        materialRepository.saveAll(
            List.of(
                MaterialFixture.material()
                    .title("글 뽑는 중")
                    .processingStatus(ProcessingStatus.EXTRACTING)
                    .create(),
                MaterialFixture.material()
                    .title("글 뽑기 실패")
                    .processingStatus(ProcessingStatus.FAILED)
                    .failureReason(FailureReason.EXTRACTION_FAILED)
                    .create(),
                MaterialFixture.material()
                    .title("나누기 실패")
                    .processingStatus(ProcessingStatus.FAILED)
                    .failureReason(FailureReason.SPLIT_FAILED)
                    .create(),
                MaterialFixture.material()
                    .title("나누는 중")
                    .processingStatus(ProcessingStatus.SPLITTING)
                    .create()
            )
        );

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.RECENTLY_ADDED, OffsetLimit.of(1, 20));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactlyInAnyOrder("나누기 실패", "나누는 중");
    }

    @Covers("172:AC-6")
    @Test
    void 삭제된_자료와_다른_회원의_자료는_목록에_없다() {
        Material deleted = MaterialFixture.material()
            .memberId(1L)
            .title("삭제한 자료")
            .processingStatus(ProcessingStatus.CONFIRMED)
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 11, 10, 0));
        materialRepository.saveAll(
            List.of(
                deleted,
                MaterialFixture.material()
                    .memberId(2L)
                    .title("다른 회원의 자료")
                    .processingStatus(ProcessingStatus.CONFIRMED)
                    .create(),
                MaterialFixture.material()
                    .memberId(1L)
                    .title("내 자료")
                    .processingStatus(ProcessingStatus.CONFIRMED)
                    .create()
            )
        );

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.RECENTLY_ADDED, OffsetLimit.of(1, 20));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactly("내 자료");
    }

    @Covers("172:AC-11")
    @Test
    void 목록에_올_자료가_페이지_크기보다_많으면_페이지_크기만큼_찾고_다음_페이지가_있다() {
        saveConfirmedMaterials("고려사", "삼국사", "조선사");

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.TITLE, OffsetLimit.of(1, 2));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactly("고려사", "삼국사");
        assertThat(slice.hasNext()).isTrue();
    }

    @Covers("172:AC-11")
    @Test
    void 마지막_페이지를_찾으면_남은_자료를_찾고_다음_페이지가_없다() {
        saveConfirmedMaterials("고려사", "삼국사", "조선사");

        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.TITLE, OffsetLimit.of(2, 2));

        assertThat(slice.materials())
            .extracting(Material::getTitle)
            .containsExactly("조선사");
        assertThat(slice.hasNext()).isFalse();
    }

    @Covers("172:AC-12")
    @Test
    void 목록에_올_자료가_없으면_빈_목록이고_다음_페이지가_없다() {
        MaterialSlice slice = materialReader.findAll(1L, MaterialSort.RECENTLY_STUDIED, OffsetLimit.of(1, 20));

        assertThat(slice.materials()).isEmpty();
        assertThat(slice.hasNext()).isFalse();
    }

    private void saveConfirmedMaterials(String... titles) {
        for (String title : titles) {
            materialRepository.save(
                MaterialFixture.material()
                    .title(title)
                    .processingStatus(ProcessingStatus.CONFIRMED)
                    .create()
            );
        }
    }

    private Material save(Material material, LocalDateTime createdAt) {
        Material saved = materialRepository.save(material);
        jdbcTemplate.update("UPDATE material SET created_at = ? WHERE id = ?", createdAt, saved.getId());

        return saved;
    }

}
