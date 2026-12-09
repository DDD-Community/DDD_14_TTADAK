package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;

/**
 * 파일 형식 하나의 바이트에서 글을 뽑는다. 형식마다 구현이 하나다. 읽을 수 없는 파일이면 {@link EncodingNotDetectedException}을 던진다.
 */
public interface FileTextExtractor {

    FileFormat format();

    String extract(byte[] content);

}
