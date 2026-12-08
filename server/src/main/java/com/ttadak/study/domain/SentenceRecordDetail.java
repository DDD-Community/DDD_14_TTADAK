package com.ttadak.study.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SentenceRecordDetail(
    Integer cellCount,
    Integer firstCorrectCount,
    Integer hintLevel,
    String answerText,
    Boolean peeked,
    List<Integer> acceptedWords
) {

}
