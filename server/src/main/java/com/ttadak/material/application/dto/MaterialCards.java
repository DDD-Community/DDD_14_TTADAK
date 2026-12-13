package com.ttadak.material.application.dto;

import com.ttadak.material.domain.MaterialCard;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialCards(
    List<MaterialCard> cards,
    boolean hasNext
) {

    public static MaterialCards of(List<MaterialCard> cards, boolean hasNext) {
        return MaterialCards.builder()
            .cards(cards)
            .hasNext(hasNext)
            .build();
    }

}
