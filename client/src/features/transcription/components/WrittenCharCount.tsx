import { cn } from '@/shared/lib/cn';

/**
 * 내가 쓴 글자 수 칸(Figma 4.1.11 "내가 쓴 글자 수"). 단계 완료 화면들이 함께 쓴다.
 * `undefined`면 받는 중이라 `–`를 보인다.
 */
export const WrittenCharCount = ({
  count,
  className,
}: {
  count: number | undefined;
  className?: string;
}) => (
  <p
    className={cn(
      'flex h-21 items-center gap-4 rounded-20 border-[1.5px] border-brand bg-default px-7 py-4.5',
      className,
    )}
  >
    <span className="text-caption-16 font-semibold text-tertiary">내가 쓴 글자 수</span>
    <span className="flex items-baseline gap-1 font-bold text-brand">
      {count === undefined ? (
        <>
          <span aria-hidden className="text-heading-40">
            –
          </span>
          <span className="sr-only">불러오는 중</span>
        </>
      ) : (
        <span className="text-heading-40">{count.toLocaleString('ko-KR')}</span>
      )}
      <span className="text-title-20">자</span>
    </span>
  </p>
);
