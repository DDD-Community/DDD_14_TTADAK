package com.ttadak.material.domain;

import java.util.List;

public record DraftSection(
    String title,
    List<String> keywords,
    String text
) {

}
