package com.ttadak.shared.logging;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** 요청 식별자를 담아 응답에 내리는 헤더. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TraceIdHeader {

    public static final String NAME = "X-Trace-Id";

}
