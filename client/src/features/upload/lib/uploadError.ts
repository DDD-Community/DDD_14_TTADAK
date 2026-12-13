import { API_ERROR_CODE, isApiRequestError } from '@/shared/api/error';

/**
 * 업로드 실패 안내. 서버 code마다 위키 policy/files "오류 문구"(s4-1)의 제목을 쓰고,
 * 위키에 없는 실패(연결 끊김 등)는 다시 시도하라고 쓴다. 토스트 한 줄이라 제목과 본문을 이어 쓴다.
 */
const MESSAGES: Record<string, string> = {
  MATERIAL_INVALID_FILE_TYPE:
    '이 형식은 올릴 수 없어요. txt·md·docx 파일과 글자로 된 PDF만 올릴 수 있어요.',
  MATERIAL_FILE_TOO_LARGE: '파일이 너무 커요. 한 번에 20MB까지 올릴 수 있어요.',
  MATERIAL_TOO_MANY_FILES: '파일은 10개까지 올릴 수 있어요.',
  MATERIAL_TEXT_TOO_SHORT: '글이 너무 짧아요. 30자 이상인 자료를 올려 주세요.',
  MATERIAL_TEXT_TOO_LONG: '글이 너무 길어요. 한 자료는 10만 자까지예요.',
  [API_ERROR_CODE.NETWORK]: '인터넷 연결을 확인하고 다시 시도해 주세요.',
  [API_ERROR_CODE.TIMEOUT]: '올리는 데 시간이 오래 걸려요. 다시 시도해 주세요.',
};

const FALLBACK = '자료를 올리지 못했어요. 다시 시도해 주세요.';

export const uploadErrorMessage = (error: unknown) =>
  (isApiRequestError(error) && MESSAGES[error.code]) || FALLBACK;
