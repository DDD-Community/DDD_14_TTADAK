import { useId, useState, type ReactNode } from 'react';

import { TitleEditor } from '@/features/section-split/components/TitleEditor';
import { formatMinutes } from '@/features/section-split/lib/estimate';
import { formatCharCount } from '@/shared/lib/charCount';
import { Chip } from '@/shared/ui';

export type SectionCardProps = {
  /** 1부터 세는 회차 번호. */
  order: number;
  /** 화면에 보일 제목. 비었으면 쓰는 곳이 "n회차"를 넘긴다. */
  title: string;
  keywords: string[];
  charCount: number;
  estimatedMinutes: number;
  /** 오른쪽 끝 자리. ⋯ 메뉴가 들어간다. */
  actions?: ReactNode;
  /** 제목을 고치는 중이면 제목 자리에 칸을 그린다. */
  editingTitle?: { initialTitle: string; onSubmit: (title: string) => void; onCancel: () => void };
  /** 제목을 누르면 부른다. 없으면 제목은 글자로만 보인다(다른 회차를 고치는 중 등). */
  onTitleClick?: () => void;
};

const STEPS = ['따라쓰기', '빈칸', '백지'] as const;

/**
 * 회차 확인의 회차 카드. Figma 컴포넌트 "회차 카드 / 회차수정"(1445:22563):
 * 높이 170, 라운드 28, 안쪽 32. 왼쪽은 회차·글자 수·제목·키워드, 오른쪽은 학습 단계·예상 시간·⋯.
 * 제목을 고치는 동안 빈 제목 오류는 키워드 줄 자리에 빨간 글로 보인다(Figma 3.2.5).
 */
export const SectionCard = ({
  order,
  title,
  keywords,
  charCount,
  estimatedMinutes,
  actions,
  editingTitle,
  onTitleClick,
}: SectionCardProps) => {
  const errorId = useId();
  const [titleError, setTitleError] = useState(false);
  const showError = editingTitle !== undefined && titleError;

  return (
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
        {editingTitle ? (
          <TitleEditor
            key={order}
            label={`${order}회차 제목`}
            initialTitle={editingTitle.initialTitle}
            errorId={errorId}
            onErrorChange={setTitleError}
            onSubmit={(next) => {
              setTitleError(false);
              editingTitle.onSubmit(next);
            }}
            onCancel={() => {
              setTitleError(false);
              editingTitle.onCancel();
            }}
          />
        ) : (
          <h3 className="text-body-24 font-bold break-keep text-primary">
            {onTitleClick ? (
              <button
                type="button"
                aria-label={`${order}회차 제목 수정: ${title}`}
                onClick={onTitleClick}
                className="cursor-text rounded-8 text-left outline-none hover:bg-subtle focus-visible:ring-3 focus-visible:ring-accent"
              >
                {title}
              </button>
            ) : (
              title
            )}
          </h3>
        )}
        {showError ? (
          <p id={errorId} role="alert" className="text-caption-14 font-semibold text-error">
            제목을 1글자 이상 입력해주세요
          </p>
        ) : (
          keywords.length > 0 && (
            <p className="text-caption-14 font-semibold text-secondary">
              {keywords.map((keyword) => `#${keyword}`).join(' ')}
            </p>
          )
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
};
