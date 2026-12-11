import type { ReactNode } from 'react';

import { DraftSectionCard } from '@/features/section-split/components/DraftSectionCard';
import { SplitTop } from '@/features/section-split/components/SplitTop';
import { formatChars, formatMinutes } from '@/features/section-split/lib/format';
import type { GetDraft200 } from '@/shared/api/generated/model';

type DraftViewProps = {
  draft: GetDraft200;
  /** 오른쪽 위 [전체 다시 나누기] [이대로 시작하기] */
  actions: ReactNode;
};

const Summary = ({ label, value }: { label: string; value: string }) => (
  <p className="text-caption-16 font-semibold text-tertiary">
    {label} <span className="text-black">{value}</span>
  </p>
);

/** 3.2 회차 확인(Figma 1198:46977). 회차가 많으면 화면이 길어지고 창이 스크롤된다. */
export const DraftView = ({ draft, actions }: DraftViewProps) => {
  const sections = draft.sections ?? [];
  const sectionCount = draft.sectionCount ?? sections.length;
  // 회차가 1개면 결과 제목을 바꿔 직접 나눌 수 있다고 알린다(SEC-08).
  const single = sectionCount === 1;

  return (
    <>
      <SplitTop
        badge={
          draft.materialTitle && (
            <p className="rounded-full bg-accent-light px-4.5 py-1.5 text-caption-14 font-semibold text-accent">
              {draft.materialTitle}
            </p>
          )
        }
        title={single ? '자료가 짧아 1회차로 만들었어요' : '회차를 확인하고 조정해 주세요'}
        description={
          single
            ? '필요하면 직접 나눌 수 있어요.'
            : '카드를 끌어 순서를 바꾸고, 제목을 눌러 수정할 수 있어요. ⋯에서 합치기·나누기·빼기를 해요.'
        }
        actions={actions}
      />
      <div className="flex flex-wrap items-center gap-x-4 gap-y-1">
        <Summary label="전체 회차" value={`${sectionCount}회차`} />
        <Summary label="총 분량" value={formatChars(draft.charCount ?? 0)} />
        <Summary label="예상 학습 시간" value={formatMinutes(draft.estimatedMinutes ?? 0)} />
      </div>
      <ul aria-label="회차 목록" className="flex flex-col gap-2">
        {sections.map((section) => (
          <DraftSectionCard key={section.sectionOrder} section={section} />
        ))}
      </ul>
    </>
  );
};
