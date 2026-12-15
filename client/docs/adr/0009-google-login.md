# 0009. Google 로그인과 토큰 관리

## 상태 (Status)

제안됨 (Proposed) — 2026-12-10. PR 리뷰에서 확정한다.

## 배경 (Context)

서버의 `POST /auth/login`은 Google Identity Services(GIS)가 준 **ID 토큰**을 받고, 액세스 토큰(30분)과 리프레시 토큰(14일)을 응답 본문으로 준다. 리프레시 토큰은 `POST /auth/reissue`에서 한 번 쓰면 새 토큰으로 바뀐다.

로그인 화면은 디자인에 맞춘 직접 만든 버튼(아이콘 포함)을 쓴다. GIS는 ID 토큰을 Google이 그리는 버튼(`renderButton`)이나 One Tap으로만 준다. 직접 만든 버튼으로 여는 OAuth 팝업은 access token이나 인가 코드를 준다.

## 결정 (Decision)

- **`@react-oauth/google`**로 GIS 스크립트를 불러오고 Google 버튼(`GoogleLogin`)을 그린다. GIS를 React에서 쓰는 가장 널리 쓰이는 래퍼이고, 스크립트 로딩과 버튼 렌더링을 맡는다. `GoogleOAuthProvider`는 앱 전체가 아니라 `GoogleLoginOverlay` 안에 둬서, Google 스크립트를 로그인 화면에서만 불러온다.
- 직접 만든 버튼 위에 **투명한 Google 버튼을 겹쳐** 클릭을 받는다(`features/auth`의 `GoogleLoginOverlay`). 버튼 모양은 디자인대로 두고 서버 계약(ID 토큰)도 그대로 지킨다. 키보드·스크린리더도 Google 버튼을 쓰도록 아래 버튼은 `inert`로 둔다.
- 토큰은 zustand store(`features/auth/store/`)에 두고 `persist`로 localStorage에 남긴다. 새로고침해도 로그인이 유지된다.
- 인증 헤더와 401 재발급은 `shared/api/auth-interceptors.ts`의 `registerAuthHandlers`가 `api` 인터셉터로 붙인다. shared는 feature를 import할 수 없어서, 토큰을 읽고 재발급하는 방법은 auth feature(`setupAuthSession`)가 앱 시작 때 넘긴다.
  - 헤더는 인증이 필요 없는 요청에도 붙인다. 서버가 공개 경로의 토큰은 읽지 않으므로(`SecurityConfig`의 `skipPublicPaths`) 문제가 없고, 공개 API 목록을 client에서 따로 맞출 필요가 없다. 토큰이 다른 호스트로 새지 않도록 절대 URL 요청에는 붙이지 않는다.
  - 재발급 여부는 경로가 아니라 서버 code로 정한다. 401이고 code가 `DEFAULT_UNAUTHENTICATED`(액세스 토큰 없음·무효)일 때만 재발급한다. 로그인·재발급 자체의 401은 code가 달라 재발급 대상이 아니다.
  - 401이면 리프레시 토큰으로 한 번 재발급하고 원래 요청을 한 번만 다시 보낸다. 동시에 난 401은 재발급 한 번을 함께 기다린다(리프레시 토큰은 한 번 쓰면 바뀐다).
  - 재발급이 `AUTH_INVALID_REFRESH_TOKEN`이면 토큰을 지우고 로그인 화면으로 보낸다. 네트워크 오류면 토큰을 지우지 않는다.
  - 여러 탭이 같은 localStorage를 쓰므로, 재발급 전과 무효 응답 뒤에 저장소를 다시 읽는다. 다른 탭이 이미 토큰을 바꿨으면 재발급하지 않고 그 토큰을 쓴다. 그래야 한 탭의 재발급 때문에 다른 탭이 로그아웃되지 않는다.
- 새 의존성: `@react-oauth/google`. 새 환경 변수: `VITE_GOOGLE_CLIENT_ID`.

고려한 대안:

- **버튼 클릭 때 One Tap(`google.accounts.id.prompt()`) 호출**: 구현이 단순하지만, 사용자가 한 번 닫으면 Google이 한동안 띄우지 않아(쿨다운) 로그인 버튼이 반응하지 않을 수 있다.
- **Google 기본 버튼을 그대로 사용**: 가장 안정적이지만 디자인한 버튼을 쓸 수 없다.
- **리다이렉트 OIDC(`response_type=id_token`)를 직접 구현**: 라이브러리 없이 직접 만든 버튼을 쓸 수 있지만, nonce 검증·콜백 라우트를 직접 만들어야 하고 페이지를 떠났다 돌아온다.
- **인가 코드 흐름으로 바꾸고 서버가 토큰 교환**: 버튼 제약이 없지만 서버 계약을 바꿔야 한다.
- **공개 API 목록을 client에 두고 헤더·재발급에서 제외**: 서버에 공개 API가 생길 때마다 사람이 맞춰야 한다. openapi의 `security`로 목록을 생성할 수도 있지만, 서버가 공개 경로의 토큰을 무시하므로 목록 자체가 필요 없는 쪽을 택했다.
- **토큰을 메모리에만 저장**: XSS로 토큰을 읽힐 위험은 줄지만 새로고침마다 다시 로그인해야 한다. 서버가 토큰을 쿠키가 아닌 본문으로 주므로 httpOnly 쿠키는 쓸 수 없다.

## 결과 (Consequences)

- Google 버튼은 iframe이라 직접 만든 버튼의 hover·active 스타일이 보이지 않는다. Google 버튼 높이는 최대 40px이라, 겹친 투명 버튼을 세로로 1.5배 늘려 60px 로그인 버튼에 맞춘다. 버튼 높이를 바꾸면 배율도 함께 바꾼다. 겹친 버튼은 `opacity: 0`이 아니라 `0.01`로 숨긴다. `0`이면 iframe의 클릭 판정이 어긋난다(2026-12-13 브라우저에서 확인).
- 투명 버튼 겹치기는 GIS가 공식으로 지원하는 방식이 아니다. GIS가 바뀌면 다시 확인한다.
- 토큰이 localStorage에 있어 XSS에 노출된다. 사용자 입력을 HTML로 그리지 않는 원칙을 지켜야 한다.
- `VITE_GOOGLE_CLIENT_ID`가 비어 있으면 Google 버튼이 뜨지 않는다. 각 환경의 출처(origin)를 Google Cloud Console의 승인된 JavaScript 출처에 등록해야 한다.
- 탭 사이 잠금은 없다. 두 탭이 같은 리프레시 토큰으로 거의 동시에 재발급하면, 진 탭이 이긴 탭의 저장보다 먼저 저장소를 읽어 로그아웃될 수 있다. 자주 생기면 Web Locks API로 재발급을 탭 사이에서 하나로 묶는다.
- 다른 탭이 다른 계정으로 로그인하면 이 탭은 새 토큰으로 요청하지만 Query 캐시는 비우지 않아 이전 계정 데이터가 남을 수 있다.
- 처음 온 Google 계정은 서버가 로그인할 때 바로 가입시킨다(서버 #143). client에는 가입 화면과 신규 회원 분기가 없다.
