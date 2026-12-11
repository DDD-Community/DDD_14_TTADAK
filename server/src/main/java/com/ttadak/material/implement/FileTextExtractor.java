package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import java.util.Set;

/**
 * 파일의 바이트에서 글을 뽑는다. 형식 하나는 구현 하나가 맡고, 구현 하나가 형식 여럿을 맡기도 한다. 글자 인코딩을 판별하지 못한 파일이면 {@link EncodingNotDetectedException}을,
 * 압축을 풀면 너무 커지는 파일이면 {@link ContentTooLargeException}을, 그 밖의 이유로 읽을 수 없는 파일이면 {@link FileNotReadableException}을 던진다.
 */
public interface FileTextExtractor {

    Set<FileFormat> formats();

    String extract(byte[] content);

}
