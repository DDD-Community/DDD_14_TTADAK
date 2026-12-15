import type { SectionRow as SectionRowModel } from '@/features/section-list/lib/sectionAction';
import { ACTIVITIES } from '@/features/section-list/lib/sectionAction';
import type { ActivityType } from '@/shared/api/generated/model/activityType';
import { formatCharCount } from '@/shared/lib/charCount';
import { cn } from '@/shared/lib/cn';
import { formatMinutes } from '@/shared/lib/minutes';
import { Button, Chip, type ChipTone } from '@/shared/ui';

export type SectionRowProps = SectionRowModel & {
  order: number;
  title: string;
  keywords: string[];
  charCount: number;
  estimatedMinutes: number;
  /** 버튼을 누르면 action.activity 단계로 간다. 그 단계 화면이 없으면 넘기지 않고, 버튼은 눌러도 아무 일이 없다. */
  onStart?: () => void;
};

const STEP_LABEL: Record<ActivityType, string> = {
  TYPING: '따라쓰기',
  BLANKS: '빈칸',
  RECALL: '백지',
};

const TONE_LABEL: Record<ChipTone, string> = {
  idle: '시작 전',
  current: '진행 중',
  done: '완료',
};

/**
 * 회차 목록의 회차 카드. Figma 4.0 "회차 카드_"(변형: 회차 시작하기·회차 이어서하기·Variant4):
 * 높이 170, 라운드 28, 안쪽 32. 왼쪽은 회차·글자 수·제목·키워드, 오른쪽은 단계 칩·예상 시간·버튼.
 * 강조하는 카드는 주황 테두리와 주 버튼이다.
 */
export const SectionRow = ({
  order,
  title,
  keywords,
  charCount,
  estimatedMinutes,
  action,
  active,
  tones,
  onStart,
}: SectionRowProps) => (
  <article
    aria-label={`${order}회차 ${title}`}
    className={cn(
      'flex min-h-42.5 flex-wrap items-center gap-x-8 gap-y-4 rounded-28 border bg-default p-8',
      active ? 'border-brand' : 'border-default',
    )}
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
      <h2 className="text-body-24 font-bold break-keep text-primary">{title}</h2>
      {keywords.length > 0 && (
        <p className="text-caption-14 font-semibold text-secondary">
          {keywords.map((keyword) => `#${keyword}`).join(' ')}
        </p>
      )}
    </div>
    {/* 좁은 화면에서는 칩 묶음과 시간·버튼이 줄을 바꾼다. */}
    <div className="flex max-w-full flex-wrap items-center gap-x-6 gap-y-3">
      <ul aria-label="학습 단계" className="flex items-center gap-1.5">
        {ACTIVITIES.map((activity) => (
          <li key={activity}>
            <Chip tone={tones[activity]} statusLabel={TONE_LABEL[tones[activity]]}>
              {STEP_LABEL[activity]}
            </Chip>
          </li>
        ))}
      </ul>
      <span className="text-caption-14 font-semibold whitespace-nowrap text-tertiary">
        {formatMinutes(estimatedMinutes)}
      </span>
      <Button
        variant={active ? 'primary' : 'secondary'}
        aria-disabled={onStart ? undefined : true}
        onClick={onStart}
      >
        {action.label}
      </Button>
    </div>
  </article>
);
