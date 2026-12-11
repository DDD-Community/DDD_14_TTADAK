import { useUploadMaterial } from '@/shared/api/generated/material/material';

// 기본 10초로는 20MB를 보내다 끊길 수 있다. 서버는 받자마자 202로 답하니 보내는 시간만 넉넉히 준다.
const UPLOAD_TIMEOUT_MS = 60_000;

/** 자료 업로드(POST /materials). 성공하면 materialId로 회차 나누는 중 화면이 처리 상태를 조회한다. */
export const useUploadMaterialMutation = () =>
  useUploadMaterial({ request: { timeout: UPLOAD_TIMEOUT_MS } });
