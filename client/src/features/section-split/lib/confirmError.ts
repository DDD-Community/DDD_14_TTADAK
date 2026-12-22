import { API_ERROR_CODE, isApiRequestError } from '@/shared/api/error';

const FALLBACK = '회차를 확정하지 못했어요. 다시 시도해 주세요.';

/** `sections[1].content` 같은 필드 이름에서 회차 번호(1부터)를 찾는다. */
const sectionNumber = (field: string) => {
  const match = /^sections\[(\d+)\]/.exec(field);
  return match ? Number(match[1]) + 1 : undefined;
};

/**
 * 확정 실패 안내(위키 policy/session-review s3-1). 거절 문구는 SEC-25 [결정 대기 Q15]라
 * 정해질 때까지 어느 회차가 걸렸는지만 알린다. 회차가 걸리는 이유는
 * 제목(빈 값·30자·줄바꿈), 빈 글, 키워드이고 회차의 글자 수로는 거절하지 않는다.
 */
export const confirmErrorMessage = (error: unknown) => {
  if (!isApiRequestError(error)) return FALLBACK;
  if (error.code === 'MATERIAL_NOT_DRAFT') return '이미 확정했거나 다시 나누는 중인 자료예요.';
  if (error.code === API_ERROR_CODE.NETWORK) return '인터넷 연결을 확인하고 다시 시도해 주세요.';
  if (error.status === 400) {
    const numbers = [...new Set(error.fieldErrors.map((item) => sectionNumber(item.field)))]
      .filter((value) => value !== undefined)
      .sort((a, b) => a - b);
    if (numbers.length > 0) {
      return `${numbers.map((value) => `${value}회차`).join(', ')}를 확정할 수 없어요. 제목과 내용을 확인해 주세요.`;
    }
  }
  return FALLBACK;
};
