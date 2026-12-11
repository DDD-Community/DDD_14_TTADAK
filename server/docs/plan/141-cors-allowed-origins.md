# Plan: 프론트 출처의 CORS 허용

- 상태: 승인
- spec: `docs/spec/141-cors-allowed-origins.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 허용 출처 설정(`CorsProperties`)을 더하고 `SecurityConfig`가 CORS를 허용하게 한다 | 표현 계층 테스트 `CorsConfigTest` (출처 둘을 설정): 허용한 출처마다 인증 없는 사전 요청이 200이고 허용 출처, 메서드 넷, 헤더 둘이 응답에 있고 자격 증명 허용이 없다 (AC-1) |
| | | 허용한 출처마다 액세스 토큰을 붙인 본 요청이 처리되고 허용 출처가 응답에 있고 자격 증명 허용이 없다 (AC-2) |
| | | 허용한 출처가 토큰 없이 인증이 필요한 API를 부르면 401 `DEFAULT_UNAUTHENTICATED`이고 허용 출처가 응답에 있다 (AC-3) |
| | | 허용하지 않은 출처의 사전 요청과 본 요청이 403이고 허용 출처가 응답에 없다 (AC-4) |
| 2 | 허용 출처 설정이 없는 경우 | 표현 계층 테스트 `CorsConfigWithoutOriginsTest`: 설정이 없을 때 서버가 뜨고, 어떤 출처의 사전 요청도 403이고 허용 출처가 응답에 없다 (AC-5) |
| 3 | `application-local.yml`에 `http://localhost:5173` 등록 | AC-6은 [문서]다. 설정 파일을 읽어 확인한다 |

## 구조
서비스, 구현 계층, DTO, 트랜잭션은 없다. 모두 `shared/security`다.

- `CorsProperties`(새로 만듦, record, `@ConfigurationProperties("ttadak.cors")`): `List<String> allowedOrigins`. 설정이 없으면 빈 목록이 되도록 `@DefaultValue`를 쓴다. `JwtProperties`와 같은 모양이다.
- `SecurityConfig`: `@EnableConfigurationProperties(CorsProperties.class)`를 붙이고 `http.cors(Customizer.withDefaults())`를 더한다. `CorsConfigurationSource` 빈 하나를 이 클래스에 둔다. 모든 경로(`/**`)에 허용 출처, 허용 메서드(GET, POST, PATCH, DELETE), 허용 헤더(`Authorization`, `Content-Type`)를 정하고, 자격 증명은 허용하지 않는다. Spring Security의 `CorsFilter`는 인증 필터보다 앞이라, 사전 요청이 인증 없이 통과하고 401 응답에도 허용 헤더가 붙는다.
- `CorsConfigTest`는 `SecurityConfigTest`처럼 `@WebMvcTest`에 `SecurityConfig`, `JwtConfig`와 탐침 컨트롤러를 `@Import`한다. 허용 출처는 `@TestPropertySource`로 둔다.
