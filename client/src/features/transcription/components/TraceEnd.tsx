import { useEffect, useId, useRef } from 'react';

import { StepIndicator } from '@/features/transcription/components/StepIndicator';
import imgCheck from '@/shared/assets/img-check-3d-orange.png';
import { Button } from '@/shared/ui';

/** 마친 단계. 단계 표시·제목·다음 버튼이 다르다 */
export type TraceEndStep = 'trace' | 'blank';

const STEP_VIEW = {
  trace: {
    states: ['done', 'current', 'todo'],
    title: '따라 쓰기 단계를 마쳤어요',
    next: '빈칸 필사 시작하기',
  },
  // Figma 0.2.2.2.10
  blank: {
    states: ['done', 'done', 'current'],
    title: '빈칸 필사 단계를 마쳤어요',
    next: '백지 필사 시작하기',
  },
} as const;

export type TraceEndProps = {
  /** 기본 `trace` */
  step?: TraceEndStep;
  sectionOrder: number;
  sectionTitle: string;
  /**
   * 쓴 글자 수(TRN-15). `undefined`면 받는 중이라 `–`를 보이고, `null`이면(서버가 주지 않음·실패) 칸을 숨긴다
   */
  writtenCharCount: number | null | undefined;
  /** 회차 목록으로. 없으면 버튼을 숨긴다(샘플 체험은 회차 목록이 없다, Figma 0.2.2.1.11) */
  onGoToList?: () => void;
  /** 다음 단계 시작하기. 없으면 버튼을 누를 수 없게 둔다 */
  onStartNext?: () => void;
};

/**
 * 따라 쓰기·빈칸 단계 완료 화면(Figma 4.1.11·0.2.2.2.10, 위키 4.6). 건너뛴 문장이 남아도 이 화면을 보인다(12/14 결정, Figma 4.1.12는 쓰지 않음).
 * 단계 표시 → 이미지 → 제목 → 회차 → 글자 수 → 버튼을 가운데에 쌓는다. 들어오면 제목에 포커스를 둔다.
 * 위 여백은 1920에서 단계 표시가 Figma 자리(헤더 아래 158)에 오게 맞춘다. 좁은 화면은 줄인다(Figma에 없음).
 */
export const TraceEnd = ({
  step = 'trace',
  sectionOrder,
  sectionTitle,
  writtenCharCount,
  onGoToList,
  onStartNext,
}: TraceEndProps) => {
  const view = STEP_VIEW[step];
  const titleId = useId();
  const titleRef = useRef<HTMLHeadingElement>(null);
  useEffect(() => {
    titleRef.current?.focus();
  }, []);

  return (
    <section
      aria-labelledby={titleId}
      className="flex flex-col items-center pt-16 text-center break-keep md:pt-[122px]"
    >
      <StepIndicator states={view.states} />
      <img
        src={imgCheck}
        alt=""
        width={268}
        height={246}
        className="mt-16 h-auto w-[268px] max-w-[60vw] object-contain"
      />
      <h1
        id={titleId}
        ref={titleRef}
        tabIndex={-1}
        className="mt-8 text-heading-36 font-bold text-primary outline-none"
      >
        {view.title}
      </h1>
      <p className="mt-3 text-caption-18 font-bold text-secondary">
        {sectionOrder}회차 · {sectionTitle}
      </p>
      {writtenCharCount !== null && (
        <p className="mt-9 flex h-21 items-center gap-4 rounded-20 border-[1.5px] border-brand bg-default px-7 py-4.5">
          <span className="text-caption-16 font-semibold text-tertiary">내가 쓴 글자 수</span>
          <span className="flex items-baseline gap-1 font-bold text-brand">
            {writtenCharCount === undefined ? (
              <>
                <span aria-hidden className="text-heading-40">
                  –
                </span>
                <span className="sr-only">불러오는 중</span>
              </>
            ) : (
              <span className="text-heading-40">{writtenCharCount.toLocaleString('ko-KR')}</span>
            )}
            <span className="text-title-20">자</span>
          </span>
        </p>
      )}
      <div className="mt-9 flex gap-3">
        {onGoToList && (
          <Button variant="secondary" onClick={onGoToList}>
            회차 목록으로
          </Button>
        )}
        <Button disabled={!onStartNext} onClick={onStartNext}>
          {view.next}
        </Button>
      </div>
    </section>
  );
};
