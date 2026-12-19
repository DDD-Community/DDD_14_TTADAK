import { useEffect, useId, useRef } from 'react';

import { StepIndicator } from '@/features/transcription/components/StepIndicator';
import { WrittenCharCount } from '@/features/transcription/components/WrittenCharCount';
import imgKeycapShadow from '@/shared/assets/img-keycap-shadow.svg';
import imgKeycap from '@/shared/assets/img-keycap.svg';

export type RecallEndProps = {
  sectionOrder: number;
  sectionTitle: string;
  /** 쓴 글자 수. 백지는 쓴 글을 그대로 센다 */
  writtenCharCount: number;
  /** 잠깐 보인 뒤 결과 화면으로 넘긴다 */
  onDone: () => void;
  /** 넘기기까지 기다리는 시간(ms). Figma에 버튼이 없어 시간으로 넘긴다 */
  delayMs?: number;
  /** 키캡과 그 그림자 그림. 기본은 코드로 그린 SVG다. 디자인 그림을 받으면 기본값 파일만 바꾼다 */
  keycapSrc?: string;
  keycapShadowSrc?: string;
};

/** 백지 완료 → 결과로 넘기기까지. 애니메이션(약 1.2초)을 보고 잠깐 머물 시간을 더했다 */
export const RECALL_END_DELAY_MS = 3200;

// 차례대로 떠오르는 요소의 시작 시각. 키캡이 내려앉은 뒤 위(단계 표시) → 아래(회차·글자 수) 순서다
const RISE = 'animate-rise motion-reduce:animate-none';
const RISE_DELAY = { steps: '450ms', section: '650ms', count: '800ms' } as const;

/**
 * 백지 단계 완료(Figma 0.2.2.3.11). 키캡이 그림자 위로 떨어지며 뒤에 주황 그라데이션이 번지고,
 * 위의 단계 표시(모두 마침)와 아래의 회차·내가 쓴 글자 수가 차례로 떠오른다. Figma 프로토타입은 되풀이하지만
 * 들어올 때 한 번만 움직인다. 버튼이 없어 `delayMs` 뒤 `onDone`을 부른다. 들어오면 제목에 포커스를 둔다.
 * 움직임 줄이기 설정이면 움직이지 않고 끝 모습을 보인다.
 */
export const RecallEnd = ({
  sectionOrder,
  sectionTitle,
  writtenCharCount,
  onDone,
  delayMs = RECALL_END_DELAY_MS,
  keycapSrc = imgKeycap,
  keycapShadowSrc = imgKeycapShadow,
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
      className="flex flex-col items-center pt-16 text-center break-keep md:pt-24"
    >
      {/*
        화면 전체에 깐 주황 타원 그라데이션(Figma export: 화면 가운데, 반지름 화면의 절반,
        brand 40% → 51.9%에서 20% → 투명). 헤더·본문 뒤에 깔고 가운데부터 번진다
      */}
      <div
        aria-hidden
        className="pointer-events-none fixed inset-0 -z-10 animate-glow-spread bg-[radial-gradient(closest-side,color-mix(in_srgb,var(--color-brand)_40%,transparent),color-mix(in_srgb,var(--color-brand)_20%,transparent)_51.9%,transparent)] motion-reduce:animate-none"
      />
      <div className={RISE} style={{ animationDelay: RISE_DELAY.steps }}>
        <StepIndicator states={['done', 'done', 'done']} />
      </div>
      {/*
        Figma 크기 그대로: 그림자 255×218은 바닥에, 키캡 241×229는 위에 가운데로 둔다.
        내려앉으면 키캡이 그림자를 덮고 왼쪽 아래 가장자리만 남는다
      */}
      <div aria-hidden className="relative mt-21 aspect-[255/246] w-[255px] max-w-[60vw]">
        <img
          src={keycapShadowSrc}
          alt=""
          className="absolute bottom-0 left-0 w-full animate-keycap-shadow motion-reduce:animate-none"
        />
        <img
          src={keycapSrc}
          alt=""
          className="absolute top-0 left-1/2 w-[94.5%] origin-bottom -translate-x-1/2 animate-keycap-drop motion-reduce:animate-none"
        />
      </div>
      <h1
        id={titleId}
        ref={titleRef}
        tabIndex={-1}
        className="mt-5 text-heading-36 font-bold text-primary outline-none"
      >
        백지 필사 단계를 마쳤어요
      </h1>
      <p
        className={`mt-12 text-caption-18 font-bold text-secondary ${RISE}`}
        style={{ animationDelay: RISE_DELAY.section }}
      >
        {sectionOrder}회차 · {sectionTitle}
      </p>
      <div className={RISE} style={{ animationDelay: RISE_DELAY.count }}>
        <WrittenCharCount count={writtenCharCount} className="mt-10" />
      </div>
    </section>
  );
};
