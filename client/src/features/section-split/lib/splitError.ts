import { API_ERROR_CODE, isApiRequestError } from '@/shared/api/error';

/**
 * 다시 나누기 요청 실패 안내. 위키에 문구가 없다. 화면이 2분을 넘겨 실패를 보여 줬는데
 * 서버가 아직 나누는 중이면 409(MATERIAL_NOT_SPLITTABLE)로 거절한다(SEC-27).
 */
export const splitErrorMessage = (error: unknown) => {
  if (isApiRequestError(error)) {
    if (error.code === 'MATERIAL_NOT_SPLITTABLE')
      return '아직 나누고 있어요. 잠시 뒤 다시 시도해 주세요.';
    if (error.code === API_ERROR_CODE.NETWORK) return '인터넷 연결을 확인하고 다시 시도해 주세요.';
  }
  return '다시 나누지 못했어요. 잠시 뒤 다시 시도해 주세요.';
};
