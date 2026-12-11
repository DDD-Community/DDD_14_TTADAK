package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

/** 글 파일(txt, md)의 바이트에서 글을 그대로 뽑는다. md의 마크다운 기호는 지우지 않는다. */
@Component
public class PlainTextExtractor implements FileTextExtractor {

    // 앞 8KB에 0x00이 있으면 글 파일이 아니다
    private static final int SIGNATURE_CHECK_SIZE = 8 * 1024;
    private static final byte NULL_BYTE = 0x00;
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
    private static final Charset CP949 = Charset.forName("CP949");

    @Override
    public Set<FileFormat> formats() {
        return Set.of(FileFormat.TXT, FileFormat.MD);
    }

    /**
     * 인코딩을 UTF-8 BOM → UTF-8 → CP949 순으로 판별해 읽고, NFC로 맞춘다. 앞 8KB에 0x00이 있거나 어느
     * 인코딩으로도 읽지 못하면 {@code ENCODING_FAILED}로 실패한다.
     */
    @Override
    public String extract(byte[] content) {
        validateSignature(content);

        String text = hasUtf8Bom(content)
            ? decode(content, UTF8_BOM.length, StandardCharsets.UTF_8)
                .orElseThrow(() -> UnextractableFileException.encodingNotDetected("인코딩을 판별하지 못함"))
            : decode(content, 0, StandardCharsets.UTF_8)
                .or(() -> decode(content, 0, CP949))
                .orElseThrow(() -> UnextractableFileException.encodingNotDetected("인코딩을 판별하지 못함"));

        return Normalizer.normalize(text, Normalizer.Form.NFC);
    }

    private void validateSignature(byte[] content) {
        int checkLength = Math.min(content.length, SIGNATURE_CHECK_SIZE);
        for (int i = 0; i < checkLength; i++) {
            if (content[i] == NULL_BYTE) {
                throw UnextractableFileException.encodingNotDetected("인코딩을 판별하지 못함");
            }
        }
    }

    private boolean hasUtf8Bom(byte[] content) {
        return content.length >= UTF8_BOM.length
            && content[0] == UTF8_BOM[0]
            && content[1] == UTF8_BOM[1]
            && content[2] == UTF8_BOM[2];
    }

    private Optional<String> decode(byte[] content, int offset, Charset charset) {
        try {
            return Optional.of(
                charset.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(content, offset, content.length - offset))
                    .toString()
            );
        } catch (CharacterCodingException ex) {
            return Optional.empty();
        }
    }

}
