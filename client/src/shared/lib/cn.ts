import { clsx, type ClassValue } from 'clsx';
import { extendTailwindMerge } from 'tailwind-merge';

// src/index.css의 커스텀 토큰 이름. tailwind-merge는 이름만 보고 종류를 알 수 없어서
// 알려 주지 않으면 text-heading-48(크기)과 text-primary(색)를 같은 종류로 보고 하나를 지운다.
// index.css에 토큰을 더하면 여기도 더한다. pnpm docs:check가 두 곳이 같은지 검사한다.
const FONT_SIZE_TOKENS = [
  'heading-48',
  'heading-40',
  'heading-36',
  'heading-32',
  'transcription-28',
  'body-24',
  'title-20',
  'caption-18',
  'caption-16',
  'caption-14',
  'caption-12',
] as const;
const RADIUS_TOKENS = [
  '2',
  '3',
  '4',
  '5',
  '6',
  '8',
  '10',
  '12',
  '14',
  '15',
  '16',
  '20',
  '24',
  '28',
  '32',
  '40',
  'full',
] as const;

const INSET_SHADOW_TOKENS = ['button'] as const;
const SHADOW_TOKENS = ['dialog', 'menu', 'toast'] as const;

const twMerge = extendTailwindMerge({
  extend: {
    theme: {
      text: [...FONT_SIZE_TOKENS],
      radius: [...RADIUS_TOKENS],
      'inset-shadow': [...INSET_SHADOW_TOKENS],
      shadow: [...SHADOW_TOKENS],
    },
  },
});

/** 조건부 className을 합치고, 충돌하는 Tailwind 클래스는 뒤쪽 값을 남긴다. */
export const cn = (...inputs: ClassValue[]) => twMerge(clsx(inputs));
