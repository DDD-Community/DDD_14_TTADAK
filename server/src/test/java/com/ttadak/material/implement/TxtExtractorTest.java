package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class TxtExtractorTest {

    private static final int SIGNATURE_CHECK_SIZE = 8 * 1024;

    private final TxtExtractor txtExtractor = new TxtExtractor();

    @Covers("53:AC-11")
    @Test
    void UTF8_BOM이_있으면_UTF8로_읽고_BOM은_남기지_않는다() {
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] content = concat(bom, "안녕하세요".getBytes(StandardCharsets.UTF_8));

        String text = txtExtractor.extract(content);

        assertThat(text).isEqualTo("안녕하세요");
    }

    @Covers("53:AC-11")
    @Test
    void BOM이_없는_UTF8_파일을_UTF8로_읽는다() {
        byte[] content = "한글 텍스트입니다".getBytes(StandardCharsets.UTF_8);

        String text = txtExtractor.extract(content);

        assertThat(text).isEqualTo("한글 텍스트입니다");
    }

    @Covers("53:AC-11")
    @Test
    void UTF8로_읽지_못하는_파일을_CP949로_읽는다() {
        byte[] content = "한글 텍스트입니다".getBytes(Charset.forName("CP949"));

        String text = txtExtractor.extract(content);

        assertThat(text).isEqualTo("한글 텍스트입니다");
    }

    @Covers("53:AC-12")
    @Test
    void UTF8과_CP949_어느_쪽으로도_읽지_못하면_인코딩_판별에_실패한다() {
        byte[] content = {(byte) 0xFF, (byte) 0xFF};

        assertThatThrownBy(() -> txtExtractor.extract(content))
            .isInstanceOf(EncodingNotDetectedException.class);
    }

    @Covers("53:AC-13")
    @Test
    void UTF16_파일은_0x00이_있어_인코딩_판별에_실패한다() {
        byte[] content = "abc".getBytes(StandardCharsets.UTF_16LE);

        assertThatThrownBy(() -> txtExtractor.extract(content))
            .isInstanceOf(EncodingNotDetectedException.class);
    }

    @Covers("53:AC-13")
    @Test
    void 앞_8KB의_마지막_바이트가_0x00이면_인코딩_판별에_실패한다() {
        byte[] content = asciiWithZeroAt(SIGNATURE_CHECK_SIZE - 1);

        assertThatThrownBy(() -> txtExtractor.extract(content))
            .isInstanceOf(EncodingNotDetectedException.class);
    }

    @Covers("53:AC-13")
    @Test
    void 앞_8KB_바로_뒤의_0x00은_시그니처_검사에_걸리지_않는다() {
        byte[] content = asciiWithZeroAt(SIGNATURE_CHECK_SIZE);

        String text = txtExtractor.extract(content);

        assertThat(text).hasSize(content.length);
    }

    @Covers("53:AC-14")
    @Test
    void 풀어_쓴_자모는_합친_글자로_바꾼다() {
        String decomposed = Normalizer.normalize("한글", Normalizer.Form.NFD);
        byte[] content = decomposed.getBytes(StandardCharsets.UTF_8);

        String text = txtExtractor.extract(content);

        assertThat(text).isEqualTo("한글");
    }

    @Covers("53:AC-16")
    @Test
    void 빈_파일은_빈_글이다() {
        String text = txtExtractor.extract(new byte[0]);

        assertThat(text).isEmpty();
    }

    private byte[] asciiWithZeroAt(int index) {
        byte[] content = new byte[SIGNATURE_CHECK_SIZE + 10];
        Arrays.fill(content, (byte) 'a');
        content[index] = 0x00;
        return content;
    }

    private byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

}
