package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class TxtExtractorTest {

    private final TxtExtractor txtExtractor = new TxtExtractor();

    @Covers("53:AC-7")
    @Test
    void UTF8_BOM이_있으면_BOM을_제거하고_텍스트를_뽑는다() {
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] text = "안녕하세요".getBytes(StandardCharsets.UTF_8);
        byte[] content = concat(bom, text);

        String result = txtExtractor.extract(content);

        assertThat(result).isEqualTo("안녕하세요");
    }

    @Covers("53:AC-7")
    @Test
    void BOM이_없는_UTF8_텍스트를_뽑는다() {
        byte[] content = "한글 텍스트입니다".getBytes(StandardCharsets.UTF_8);

        String result = txtExtractor.extract(content);

        assertThat(result).isEqualTo("한글 텍스트입니다");
    }

    @Covers("53:AC-7")
    @Test
    void CP949_텍스트를_뽑는다() {
        byte[] content = "한글 텍스트입니다".getBytes(Charset.forName("CP949"));

        String result = txtExtractor.extract(content);

        assertThat(result).isEqualTo("한글 텍스트입니다");
    }

    @Covers("53:AC-7")
    @Test
    void 인코딩을_판별하지_못하면_예외를_던진다() {
        // UTF-8도 CP949도 아닌 바이트 시퀀스
        byte[] content = {(byte) 0x80, (byte) 0x81, (byte) 0x82, (byte) 0x83,
            (byte) 0x84, (byte) 0x85, (byte) 0x86, (byte) 0x87};

        assertThatThrownBy(() -> txtExtractor.extract(content))
            .isInstanceOf(EncodingNotDetectedException.class);
    }

    private byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

}
