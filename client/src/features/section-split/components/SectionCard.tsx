import type { ReactNode } from 'react';

import { formatMinutes } from '@/features/section-split/lib/estimate';
import { formatCharCount } from '@/shared/lib/charCount';
import { Chip } from '@/shared/ui';

export type SectionCardProps = {
  /** 1부터 세는 회차 번호. */
  order: number;
  title: string;
  keywords: string[];
  charCount: number;
  estimatedMinutes: number;
  /** 오른쪽 끝 자리. ⋯ 버튼(#110)이 들어간다. */
  actions?: ReactNode;
};

const STEPS = ['따라쓰기', '빈칸', '백지'] as const;

/**
 * 회차 확인의 회차 카드. Figma 컴포넌트 "회차 카드 / 회차수정"(1445:22563):
 * 높이 170, 라운드 28, 안쪽 32. 왼쪽은 회차·글자 수·제목·키워드, 오른쪽은 학습 단계·예상 시간.
 */
export const SectionCard = ({
  order,
  title,
  keywords,
  charCount,
  estimatedMinutes,
  actions,
}: SectionCardProps) => (
  <article
    aria-label={`${order}회차 ${title}`}
    className="flex min-h-42.5 flex-wrap items-center gap-x-8 gap-y-4 rounded-28 border border-default bg-default p-8"
  >
    <div className="flex min-w-0 flex-1 basis-60 flex-col gap-2">
      <div className="flex items-center gap-3">
        <span className="shrink-0 rounded-full bg-brand-light px-2.5 py-1 text-caption-14 font-semibold whitespace-nowrap text-brand">
          {order}회차
        </span>
        <span className="text-caption-14 font-semibold whitespace-nowrap text-tertiary">
          {formatCharCount(charCount)}
        </span>
      </div>
      <h3 className="text-body-24 font-bold break-keep text-primary">{title}</h3>
      {keywords.length > 0 && (
        <p className="text-caption-14 font-semibold text-secondary">
          {keywords.map((keyword) => `#${keyword}`).join(' ')}
        </p>
      )}
    </div>
    <div className="flex shrink-0 items-center gap-6">
      <ul aria-label="학습 단계" className="flex items-center gap-1.5">
        {STEPS.map((step) => (
          <li key={step}>
            <Chip>{step}</Chip>
          </li>
        ))}
      </ul>
      <span className="text-caption-14 font-semibold whitespace-nowrap text-tertiary">
        {formatMinutes(estimatedMinutes)}
      </span>
      {actions}
    </div>
  </article>
);
