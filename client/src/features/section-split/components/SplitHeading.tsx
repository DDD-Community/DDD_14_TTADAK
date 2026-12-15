import type { ReactNode } from 'react';

export type SplitSource = {
  /** 칩 앞 형식 배지. 예: PDF, TXT, 텍스트 */
  badge: string;
  /** 칩 글. 파일 이름이나 자료 이름 */
  label: string;
};

export type SplitHeadingProps = {
  title: string;
  /** 없으면 설명 줄을 그리지 않는다. */
  description?: string;
  /** 올린 자료 칩. 모르면(내 자료에서 다시 들어오면) 칩을 그리지 않는다. */
  source?: SplitSource;
  /** 오른쪽 위 버튼 자리 */
  actions?: ReactNode;
};

/**
 * 회차 구분 화면 위쪽. Figma 3.1 "상단 영역"(1198:46766): 왼쪽 칩·제목·설명, 오른쪽 아래 맞춤 버튼.
 * 칩의 쪽 수는 12/08부터 보여 주지 않는다(SEC-19).
 */
export const SplitHeading = ({ title, description, source, actions }: SplitHeadingProps) => (
  <div className="flex flex-wrap items-end justify-between gap-6">
    <div className="flex max-w-full flex-col gap-3">
      {source && (
        <p className="flex items-center gap-2 max-w-full self-start rounded-full bg-accent-light px-4.5 py-1.5">
          <span className="shrink-0 rounded-4 bg-accent px-1.5 py-0.5 text-caption-12 font-semibold whitespace-nowrap text-white">
            {source.badge}
          </span>
          <span className="truncate text-caption-14 font-semibold text-accent">{source.label}</span>
        </p>
      )}
      <h1 className="text-heading-40 font-bold text-primary">{title}</h1>
      {description && <p className="text-caption-18 font-bold text-secondary">{description}</p>}
    </div>
    {actions && <div className="flex flex-wrap gap-3">{actions}</div>}
  </div>
);
