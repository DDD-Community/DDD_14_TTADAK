package com.ttadak.study.presentation.dto;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.study.application.dto.OpenedStudy;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record StudyOpenResponse(
    @Schema(description = "판의 id. 칸 수와 문장 기록을 이 판에 보낸다", example = "501")
    Long studyRecordId,

    @Schema(description = "단계", example = "TYPING")
    Activity activity,

    @Schema(description = "회차 번호. 1부터 센다", example = "1")
    int sectionOrder,

    @Schema(description = "회차 제목", example = "선사 시대부터 고조선")
    String sectionTitle,

    @Schema(description = "이어 하기 위치. 판에서 마지막으로 연 문장의 순번이다. 연 문장이 없으면 0이다", example = "2")
    int lastOpenedSeq,

    @Schema(description = "회차의 문장. 순번의 순서다")
    List<StudySentenceResponse> sentences
) {

    public static StudyOpenResponse from(OpenedStudy openedStudy) {
        StudyRecord studyRecord = openedStudy.studyRecord();
        Section section = openedStudy.section();

        List<StudySentenceResponse> sentences = openedStudy.sentences()
            .stream()
            .map(sentence -> StudySentenceResponse.of(sentence, openedStudy.writtenSentenceIds()))
            .toList();

        return StudyOpenResponse.builder()
            .studyRecordId(studyRecord.getId())
            .activity(studyRecord.getActivity())
            .sectionOrder(section.getSectionOrder())
            .sectionTitle(section.getTitle())
            .lastOpenedSeq(studyRecord.getLastOpenedSeq())
            .sentences(sentences)
            .build();
    }

    @Builder(access = AccessLevel.PRIVATE)
    public record StudySentenceResponse(
        @Schema(description = "문장 id", example = "9002")
        Long sentenceId,

        @Schema(description = "회차 안에서 문장의 차례. 1부터 센다", example = "2")
        int seq,

        @Schema(description = "문장이 속한 문단의 차례. 1부터 센다. 같은 문단의 문장은 한 문단으로 보여 준다", example = "2")
        int paragraphSeq,

        @Schema(description = "문장의 글. 칠 수 없는 글자도 들어 있다. 브라우저가 이 글로 칠 글을 만든다", example = "명반응 → 암반응 순서로 일어난다.")
        String text,

        @Schema(description = "이 판에 문장 기록이 있으면 true다. 칸 수가 0인 문장은 브라우저가 씀으로 다룬다", example = "false")
        boolean written
    ) {

        public static StudySentenceResponse of(Sentence sentence, Set<Long> writtenSentenceIds) {
            return StudySentenceResponse.builder()
                .sentenceId(sentence.getId())
                .seq(sentence.getSeq())
                .paragraphSeq(sentence.getParagraphSeq())
                .text(sentence.getText())
                .written(writtenSentenceIds.contains(sentence.getId()))
                .build();
        }

    }

}
