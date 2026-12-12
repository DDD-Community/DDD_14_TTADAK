package com.ttadak.section.fixture;

import com.ttadak.section.domain.ClozeRange;
import com.ttadak.section.domain.Sentence;
import java.util.List;

public final class SentenceFixture {

    private Long sectionId = 1L;
    private int seq = 1;
    private int paragraphSeq = 1;
    private String text = "신석기 시대에는 빗살무늬 토기를 만들고 농경을 시작하였다.";
    private List<ClozeRange> clozeRanges = List.of(new ClozeRange(0, 3, "핵심어"));

    private SentenceFixture() {
    }

    public static SentenceFixture sentence() {
        return new SentenceFixture();
    }

    public SentenceFixture sectionId(Long sectionId) {
        this.sectionId = sectionId;
        return this;
    }

    public SentenceFixture seq(int seq) {
        this.seq = seq;
        return this;
    }

    public SentenceFixture text(String text) {
        this.text = text;
        return this;
    }

    public SentenceFixture clozeRanges(List<ClozeRange> clozeRanges) {
        this.clozeRanges = clozeRanges;
        return this;
    }

    public Sentence create() {
        return Sentence.confirm(sectionId, seq, paragraphSeq, text, clozeRanges);
    }

}
