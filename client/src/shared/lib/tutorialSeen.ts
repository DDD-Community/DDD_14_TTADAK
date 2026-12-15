// 처음 안내(튜토리얼)를 본 적이 있는지 브라우저에 남긴다. 계정이 아니라 브라우저 기준이다.
// 저장소를 쓸 수 없는 환경(사파리 사생활 보호 등)이면 매번 처음으로 본다.

const keyOf = (id: string) => `ttadak.tutorial-seen.${id}`;

/** `id` 안내를 이 브라우저에서 닫은 적이 있는지 */
export function hasSeenTutorial(id: string): boolean {
  try {
    return window.localStorage.getItem(keyOf(id)) === '1';
  } catch {
    return false;
  }
}

/** `id` 안내를 닫았다고 남긴다 */
export function markTutorialSeen(id: string): void {
  try {
    window.localStorage.setItem(keyOf(id), '1');
  } catch {
    // 남기지 못하면 다음에 다시 보일 뿐이다
  }
}
