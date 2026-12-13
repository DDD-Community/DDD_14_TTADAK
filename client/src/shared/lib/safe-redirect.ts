/**
 * 로그인 뒤 돌아갈 주소로 쓸 수 있는 값만 남긴다. 앱 안의 경로(`/`로 시작)만 받는다.
 * `//host`나 `/\host`는 브라우저가 다른 출처로 해석하므로 버린다(열린 리다이렉트 방지).
 * 브라우저는 URL의 탭·줄바꿈을 지우고 읽어서 `/\t/host`도 `//host`가 되므로, 제어 문자가 있으면 버린다.
 */
export const toSafeRedirect = (value: unknown): string | undefined => {
  if (typeof value !== 'string' || !value.startsWith('/')) return undefined;
  // oxlint-disable-next-line no-control-regex -- 제어 문자를 찾는 것이 목적이다.
  if (/[\u0000-\u001f\u007f]/.test(value)) return undefined;
  if (value.startsWith('//') || value.startsWith('/\\')) return undefined;
  return value;
};
