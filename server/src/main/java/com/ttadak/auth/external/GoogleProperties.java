package com.ttadak.auth.external;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ttadak.auth.google")
record GoogleProperties(
    String clientId,
    List<String> issuers,
    String jwkSetUri
) {

    /** 설정 바인딩은 풀지 못한 자리표시자를 그대로 넣어서, 클라이언트 ID의 환경 변수는 비어 있는 기본값을 두고 여기서 막는다. */
    GoogleProperties {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalStateException("Google 클라이언트 ID(GOOGLE_CLIENT_ID)가 없습니다.");
        }
    }

}
