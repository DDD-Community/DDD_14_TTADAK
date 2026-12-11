import { formatMinutes } from '@/features/section-split/lib/estimate';
import { formatCharCount } from '@/shared/lib/charCount';

export type SplitSummaryProps = {
  sectionCount: number;
  charCount: number;
  estimatedMinutes: number;
};

/** 회차 목록 위의 합계 줄. Figma 3.2 "진행 상황"(1198:46990): 이름은 회색, 값은 검정. */
export const SplitSummary = ({ sectionCount, charCount, estimatedMinutes }: SplitSummaryProps) => {
  const rows = [
    ['전체 회차', `${sectionCount}회차`],
    ['총 분량', formatCharCount(charCount)],
    ['예상 학습 시간', formatMinutes(estimatedMinutes)],
  ] as const;
  return (
    <dl className="flex flex-wrap items-center gap-x-4 gap-y-1 text-caption-16 font-semibold">
      {rows.map(([name, value]) => (
        <div key={name} className="flex gap-1 whitespace-nowrap">
          <dt className="text-tertiary">{name}</dt>
          <dd className="text-black">{value}</dd>
        </div>
      ))}
    </dl>
  );
};
