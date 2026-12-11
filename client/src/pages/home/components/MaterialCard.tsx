import type { ReactNode } from 'react';

import { cn } from '@/shared/lib/cn';

export type MaterialCardProps = {
  /** 자료 이름 */
  title: ReactNode;
  /** 제목 아래 작은 글씨. 예: "4회차 · 12,400자", 처리 중·실패 안내 */
  meta?: ReactNode;
  /** 진행 막대(<ProgressBar />). 없으면 자리만 비워 버튼 위치를 맞춘다. */
  progress?: ReactNode;
  /** 진행 막대 아래 왼쪽. 예: "4회차 중 1회차 완료" */
  progressStartLabel?: ReactNode;
  /** 진행 막대 아래 오른쪽. 예: "2시간 전" */
  progressEndLabel?: ReactNode;
  /** 아래 큰 버튼. 카드 폭에 맞춰 늘어난다. */
  action: ReactNode;
  /** 오른쪽 위 ⋯ 메뉴(<DropdownMenu />) */
  menu?: ReactNode;
  /** 주황 테두리로 강조한다. */
  active?: boolean;
  className?: string;
};

/**
 * 내 자료 화면의 자료 카드. API·서버 상태를 모르고, 부모가 상태에 맞춰 만든 요소를 자리에 배치만 한다.
 * DropdownMenu가 카드 밖으로 떠야 하므로 overflow-hidden을 쓰지 않는다.
 */
export const MaterialCard = ({
  title,
  meta,
  progress,
  progressStartLabel,
  progressEndLabel,
  action,
  menu,
  active = false,
  className,
}: MaterialCardProps) => (
  <article
    className={cn(
      'flex h-full flex-col rounded-40 border-[1.5px] bg-default p-8',
      active ? 'border-brand' : 'border-default',
      className,
    )}
  >
    <div className="flex items-start justify-between gap-3">
      <h2 className="min-w-0 flex-1 truncate pt-1.5 text-title-20 font-bold text-primary">
        {title}
      </h2>
      {menu}
    </div>
    {meta && <div className="mt-2 text-caption-16 font-semibold text-secondary">{meta}</div>}

    <div className="mt-auto flex flex-col pt-15">
      {progress ?? <div aria-hidden className="h-1.5" />}
      <div className="mt-3 flex min-h-6 items-center justify-between gap-3 text-caption-14 font-semibold">
        <span className="min-w-0 truncate text-secondary">{progressStartLabel}</span>
        <span className="shrink-0 text-tertiary">{progressEndLabel}</span>
      </div>
      <div className="mt-4 flex flex-col">{action}</div>
    </div>
  </article>
);
