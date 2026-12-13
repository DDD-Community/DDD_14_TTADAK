import { useEffect, useId, useRef } from 'react';

import { StepIndicator } from '@/features/transcription/components/StepIndicator';
import imgCheck from '@/shared/assets/img-check-3d-orange.png';
import imgX from '@/shared/assets/img-x-3d.png';
import { Button } from '@/shared/ui';

export type TraceEndProps = {
  sectionOrder: number;
  sectionTitle: string;
  /** 안 쓴 문장 수. 0이면 단계 완료(4.1.11), 1 이상이면 건너뛴 문장 안내(4.1.12) */
  remaining: number;
  /** 쓴 글자 수(TRN-15). 단계를 마쳤을 때만 보인다 */
  writtenCharCount: number;
  onGoToList: () => void;
  /** 남은 문장 쓰기. 건너뛴 문장 안내에서만 보인다 */
  onResume: () => void;
  /** 빈칸 필사 시작하기. 없으면 버튼을 누를 수 없게 둔다(빈칸 화면 전) */
  onStartNext?: () => void;
};

/**
 * 따라 쓰기 단계 끝 화면. 단계를 마치면 Figma 4.1.11(위키 4.6), 끝을 넘겼는데 안 쓴 문장이 남으면 4.1.12(위키 4.7).
 * 단계 표시 → 이미지 → 제목 → 회차 → 글자 수 → 버튼을 가운데에 쌓는다. 들어오면 제목에 포커스를 둔다.
 * 위 여백은 1920에서 단계 표시가 Figma 자리(헤더 아래 158)에 오게 맞춘다. 좁은 화면은 줄인다(Figma에 없음).
 */
export const TraceEnd = ({
  sectionOrder,
  sectionTitle,
  remaining,
  writtenCharCount,
  onGoToList,
  onResume,
  onStartNext,
}: TraceEndProps) => {
  const done = remaining === 0;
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
      <StepIndicator states={done ? ['done', 'current', 'todo'] : ['current', 'todo', 'todo']} />
      <img
        src={done ? imgCheck : imgX}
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
        {/* 안 쓴 문장이 남으면 "마쳤어요"를 쓰지 않는다(LOG-904) */}
        {done ? '따라 쓰기 단계를 마쳤어요' : `${remaining}문장이 남았어요`}
      </h1>
      <p className="mt-3 text-caption-18 font-bold text-secondary">
        {sectionOrder}회차 · {sectionTitle}
      </p>
      {/* 쓴 글자 수는 단계를 마쳤을 때만 보인다(TRN-15). Figma 4.1.12에는 있지만 위키가 고칠 프레임으로 적어 둠 */}
      {done && (
        <p className="mt-9 flex h-21 items-center gap-4 rounded-20 border-[1.5px] border-brand bg-default px-7 py-4.5">
          <span className="text-caption-16 font-semibold text-tertiary">내가 쓴 글자 수</span>
          <span className="flex items-baseline gap-1 font-bold text-brand">
            <span className="text-heading-40">{writtenCharCount.toLocaleString('ko-KR')}</span>
            <span className="text-title-20">자</span>
          </span>
        </p>
      )}
      <div className="mt-9 flex gap-3">
        <Button variant="secondary" onClick={onGoToList}>
          회차 목록으로
        </Button>
        {done ? (
          <Button disabled={!onStartNext} onClick={onStartNext}>
            빈칸 필사 시작하기
          </Button>
        ) : (
          <Button onClick={onResume}>남은 문장 쓰기</Button>
        )}
      </div>
    </section>
  );
};
