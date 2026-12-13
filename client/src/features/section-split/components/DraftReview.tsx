import { useState } from 'react';

import { SectionCard } from '@/features/section-split/components/SectionCard';
import { SplitHeading, type SplitSource } from '@/features/section-split/components/SplitHeading';
import { SplitSummary } from '@/features/section-split/components/SplitSummary';
import { displayTitle, fromDraft, summarize } from '@/features/section-split/model/draftSections';
import type { GetDraft200 } from '@/shared/api/generated/model/getDraft200';
import { Button } from '@/shared/ui';

export type DraftReviewProps = {
  draft: NonNullable<GetDraft200>;
  source?: SplitSource;
  /** 전체 다시 나누기(#109). 없으면 버튼을 누를 수 없다. */
  onRegenerate?: () => void;
  /** 이대로 시작하기(#107). 없으면 버튼을 누를 수 없다. */
  onConfirm?: () => void;
};

/**
 * 회차 확인(위키 3.2, Figma 1198:46977). 초안을 화면 목록으로 받아 카드로 보여 준다.
 * 고친 목록은 이 화면에만 있고, 확정할 때 한 번에 보낸다(SEC-22). 회차가 하나면 짧은 자료라고 알린다.
 */
export const DraftReview = ({ draft, source, onRegenerate, onConfirm }: DraftReviewProps) => {
  const [items] = useState(() => fromDraft(draft));
  const summary = summarize(items);
  const single = items.length === 1;

  return (
    <>
      <SplitHeading
        title={single ? '자료가 짧아 1회차로 만들었어요' : '회차를 확인하고 조정해 주세요'}
        description={
          single
            ? '나누고 싶으면 ⋯의 직접 내용 수정하기에서 문단 사이를 나눌 수 있어요.'
            : '카드를 끌어 순서를 바꾸고, 제목을 눌러 수정할 수 있어요. ⋯에서 합치기·나누기·빼기를 해요.'
        }
        source={source}
        actions={
          <>
            <Button variant="secondary" disabled={!onRegenerate} onClick={onRegenerate}>
              전체 다시 나누기
            </Button>
            <Button disabled={!onConfirm} onClick={onConfirm}>
              이대로 시작하기
            </Button>
          </>
        }
      />
      <SplitSummary {...summary} />
      <ol aria-label="회차 목록" className="flex flex-col gap-2">
        {items.map((item, index) => (
          <li key={item.key}>
            <SectionCard
              order={index + 1}
              title={displayTitle(item, index)}
              keywords={item.keywords}
              charCount={item.charCount}
              estimatedMinutes={item.estimatedMinutes}
            />
          </li>
        ))}
      </ol>
    </>
  );
};
