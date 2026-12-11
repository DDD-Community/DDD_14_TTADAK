package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import java.util.Set;

/**
 * 파일의 바이트에서 글을 뽑는다. 형식 하나는 구현 하나가 맡고, 구현 하나가 형식 여럿을 맡기도 한다. 파일의 문제로 글을 뽑지 못하면 그 실패 이유를 담아
 * {@link UnextractableFileException}을 던진다.
 */
public interface FileTextExtractor {

    Set<FileFormat> formats();

    String extract(byte[] content);

}
