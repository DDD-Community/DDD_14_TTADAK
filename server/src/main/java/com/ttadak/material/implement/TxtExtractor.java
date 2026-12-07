package com.ttadak.material.implement;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class TxtExtractor {

    /** 인코딩을 UTF-8 BOM → UTF-8 → CP949 순으로 판별한다 (LOG-202 인코딩). */
    public String extract(byte[] content) {
        if (content.length >= 3 && content[0] == (byte) 0xEF
            && content[1] == (byte) 0xBB && content[2] == (byte) 0xBF) {
            return decodeUtf8(content, 3);
        }
        if (tryDecode(content, StandardCharsets.UTF_8)) {
            return decodeUtf8(content, 0);
        }
        Charset cp949 = Charset.forName("CP949");
        if (tryDecode(content, cp949)) {
            return decode(content, 0, cp949);
        }
        throw new EncodingNotDetectedException();
    }

    private String decodeUtf8(byte[] content, int offset) {
        return new String(content, offset, content.length - offset, StandardCharsets.UTF_8);
    }

    private String decode(byte[] content, int offset, Charset charset) {
        return new String(content, offset, content.length - offset, charset);
    }

    private boolean tryDecode(byte[] content, Charset charset) {
        CharsetDecoder decoder = charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            CharBuffer result = decoder.decode(ByteBuffer.wrap(content));
            return result.length() > 0;
        } catch (Exception e) {
            return false;
        }
    }

}
