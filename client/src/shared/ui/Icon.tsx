import { cn } from '@/shared/lib/cn';

export type IconProps = {
  /** shared/assets의 icon-*.svg를 import한 주소 */
  src: string;
  /** 크기(size-*)와 색(text-*)을 준다. 색은 currentColor를 따른다. */
  className?: string;
};

/**
 * 한 가지 색 아이콘. Figma 아이콘/에셋(386:8160)의 SVG를 마스크로 써서 글자 색(currentColor)으로 칠한다.
 * 장식용이라 스크린리더에서는 숨긴다. 뜻이 있는 아이콘은 옆에 글자나 aria-label을 둔다.
 */
export const Icon = ({ src, className }: IconProps) => (
  <span
    aria-hidden
    className={cn(
      'inline-block size-6 shrink-0 bg-current mask-contain mask-center mask-no-repeat',
      className,
    )}
    style={{ maskImage: `url("${src}")` }}
  />
);
