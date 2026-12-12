package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.section.domain.Sentence;
import com.ttadak.section.fixture.SentenceFixture;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class SentenceReaderTest {

    private static final Long SECTION_ID = 1L;
    private static final Long OTHER_SECTION_ID = 2L;

    private final SentenceReader sentenceReader;
    private final SentenceRepository sentenceRepository;

    @Covers("163:AC-1")
    @Test
    void 회차의_문장을_저장한_차례와_관계없이_순번의_순서로_읽는다() {
        sentenceRepository.saveAll(
            List.of(
                SentenceFixture.sentence()
                    .sectionId(SECTION_ID)
                    .seq(2)
                    .create(),
                SentenceFixture.sentence()
                    .sectionId(SECTION_ID)
                    .seq(1)
                    .create(),
                SentenceFixture.sentence()
                    .sectionId(SECTION_ID)
                    .seq(3)
                    .create()
            )
        );

        List<Sentence> sentences = sentenceReader.findAll(SECTION_ID);

        assertThat(sentences).extracting(Sentence::getSeq).containsExactly(1, 2, 3);
    }

    @Covers("163:AC-1")
    @Test
    void 다른_회차의_문장과_삭제된_문장은_읽지_않는다() {
        Sentence deleted = SentenceFixture.sentence()
            .sectionId(SECTION_ID)
            .seq(2)
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 12, 10, 0));
        sentenceRepository.saveAll(
            List.of(
                SentenceFixture.sentence()
                    .sectionId(SECTION_ID)
                    .seq(1)
                    .create(),
                deleted,
                SentenceFixture.sentence()
                    .sectionId(OTHER_SECTION_ID)
                    .seq(1)
                    .create()
            )
        );

        List<Sentence> sentences = sentenceReader.findAll(SECTION_ID);

        assertThat(sentences)
            .extracting(Sentence::getSectionId, Sentence::getSeq)
            .containsExactly(tuple(SECTION_ID, 1));
    }

    @Covers("165:AC-2")
    @Test
    void 회차의_문장_수는_다른_회차의_문장과_삭제된_문장을_세지_않는다() {
        Sentence deleted = SentenceFixture.sentence()
            .sectionId(SECTION_ID)
            .seq(3)
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 12, 10, 0));
        sentenceRepository.saveAll(
            List.of(
                SentenceFixture.sentence()
                    .sectionId(SECTION_ID)
                    .seq(1)
                    .create(),
                SentenceFixture.sentence()
                    .sectionId(SECTION_ID)
                    .seq(2)
                    .create(),
                deleted,
                SentenceFixture.sentence()
                    .sectionId(OTHER_SECTION_ID)
                    .seq(1)
                    .create()
            )
        );

        int sentenceCount = sentenceReader.count(SECTION_ID);

        assertThat(sentenceCount).isEqualTo(2);
    }

}
