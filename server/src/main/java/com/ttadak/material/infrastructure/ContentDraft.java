package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.DraftSection;
import java.util.List;

/** 자료 본문에서 초안만 읽은 값. 원문은 읽지 않는다. */
public interface ContentDraft {

    Long getMaterialId();

    List<DraftSection> getDraft();

}
