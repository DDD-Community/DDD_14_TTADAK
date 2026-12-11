import type { ReactNode } from 'react';

type SplitTopProps = {
  title: string;
  description: string;
  /** 제목 위의 자료 칩 */
  badge?: ReactNode;
  /** 오른쪽 아래 버튼들([전체 다시 나누기] [이대로 시작하기]) */
  actions: ReactNode;
};

/** 3.1·3.2의 위쪽 영역(Figma "상단 영역"). 버튼은 제목 영역 아래쪽에 맞춘다. */
export const SplitTop = ({ title, description, badge, actions }: SplitTopProps) => (
  <div className="flex flex-wrap items-end justify-between gap-6">
    <div className="flex min-w-0 flex-col items-start gap-3">
      {badge}
      <h1 className="text-heading-40 font-bold text-primary">{title}</h1>
      <p className="text-caption-18 font-bold text-secondary">{description}</p>
    </div>
    <div className="flex flex-wrap gap-3">{actions}</div>
  </div>
);
