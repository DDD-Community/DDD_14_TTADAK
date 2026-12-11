import {
  formatChars,
  formatMinutes,
  sectionTitle,
  visibleKeywords,
} from '@/features/section-split/lib/format';
import type { DraftSection } from '@/shared/api/generated/model';

// 확정 전이라 세 단계 모두 시작 전이다(openapi `getDraft`).
const STEPS = ['따라쓰기', '빈칸', '백지'] as const;

/** 회차 카드(Figma "회차 카드_" 1445:22546). 번호·글자 수·제목·키워드·학습 단계·예상 시간. */
export const DraftSectionCard = ({ section }: { section: DraftSection }) => {
  const title = sectionTitle(section);
  const keywords = visibleKeywords(section.keywords);

  return (
    <li
      aria-label={`${section.sectionOrder}회차 ${title}`}
      className="flex min-h-[170px] flex-wrap items-center gap-x-8 gap-y-4 rounded-28 border border-default bg-default p-8"
    >
      <div className="flex min-w-0 flex-1 basis-60 flex-col items-start gap-2">
        <div className="flex items-center gap-3 whitespace-nowrap">
          <span className="rounded-full bg-brand-light px-2.5 py-1 text-caption-14 font-semibold text-brand">
            {section.sectionOrder}회차
          </span>
          <span className="text-caption-14 font-semibold text-tertiary">
            {formatChars(section.charCount ?? 0)}
          </span>
        </div>
        <h2 className="max-w-full text-body-24 font-bold break-words text-primary">{title}</h2>
        {keywords.length > 0 && (
          <p className="text-caption-14 font-semibold text-secondary">
            {keywords.map((keyword) => `#${keyword}`).join(' ')}
          </p>
        )}
      </div>
      <div className="flex shrink-0 items-center gap-6">
        <ul aria-label="학습 단계" className="flex gap-1.5">
          {STEPS.map((step) => (
            <li
              key={step}
              className="rounded-full bg-subtle py-1.5 pr-3.5 pl-3 text-caption-14 font-semibold text-tertiary"
            >
              {step}
            </li>
          ))}
        </ul>
        <span className="text-caption-14 font-semibold whitespace-nowrap text-tertiary">
          {formatMinutes(section.estimatedMinutes ?? 0)}
        </span>
      </div>
    </li>
  );
};
