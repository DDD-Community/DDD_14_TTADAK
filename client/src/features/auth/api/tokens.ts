import type { AuthTokens } from '@/features/auth/store/authStore';
import { invalidResponseError } from '@/shared/api/error';
import type { TokenResponse } from '@/shared/api/generated/model';

/** 스펙상 토큰 필드가 optional이라, 둘 중 하나라도 없으면 계약이 어긋난 응답으로 본다. */
export const requireTokens = ({ accessToken, refreshToken }: TokenResponse): AuthTokens => {
  if (!accessToken || !refreshToken) throw invalidResponseError(200);
  return { accessToken, refreshToken };
};
