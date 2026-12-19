import { useEffect, useId, useRef } from 'react';

import imgRecallDone from '@/shared/assets/img-recall-done-placeholder.svg';

export type RecallEndProps = {
  /** 그림 주소. 기본은 자리 표시 그림이다. 실제 그림(gif)이 오면 이 기본값의 파일만 바꾼다 */
  src?: string;
  /** 잠깐 보인 뒤 결과 화면으로 넘긴다 */
  onDone: () => void;
  /** 넘기기까지 기다리는 시간(ms). Figma에 버튼이 없어 시간으로 넘긴다 */
  delayMs?: number;
};

/** 백지 완료 → 결과로 넘기기까지. Figma 프로토타입 값이 오면 바꾼다 */
export const RECALL_END_DELAY_MS = 2000;

/**
 * 백지 단계 완료(Figma 0.2.2.3.11). 그림과 "백지 필사 단계를 마쳤어요"만 가운데에 두고,
 * `delayMs` 뒤 `onDone`을 부른다. 들어오면 제목에 포커스를 둔다.
 */
export const RecallEnd = ({
  src = imgRecallDone,
  onDone,
  delayMs = RECALL_END_DELAY_MS,
}: RecallEndProps) => {
  const titleId = useId();
  const titleRef = useRef<HTMLHeadingElement>(null);
  const onDoneRef = useRef(onDone);
  useEffect(() => {
    onDoneRef.current = onDone;
  });

  useEffect(() => {
    titleRef.current?.focus();
    const timer = setTimeout(() => onDoneRef.current(), delayMs);
    return () => clearTimeout(timer);
  }, [delayMs]);

  return (
    <section
      aria-labelledby={titleId}
      className="flex flex-col items-center pt-24 text-center break-keep md:pt-[200px]"
    >
      <img
        src={src}
        alt=""
        width={268}
        height={268}
        className="h-auto w-[268px] max-w-[60vw] object-contain"
      />
      <h1
        id={titleId}
        ref={titleRef}
        tabIndex={-1}
        className="mt-10 text-heading-36 font-bold text-primary outline-none"
      >
        백지 필사 단계를 마쳤어요
      </h1>
    </section>
  );
};
