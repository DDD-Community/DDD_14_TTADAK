import { SplitTop } from '@/features/section-split/components/SplitTop';
import { cn } from '@/shared/lib/cn';
import type { MaterialStatus } from '@/shared/api/generated/model';
import { Button } from '@/shared/ui';

// 서버 상태마다 진행 문구(openapi `getMaterialStatus`). 상태를 아직 모르면 나누는 중으로 둔다.
const PROGRESS_LABEL: Partial<Record<MaterialStatus, string>> = {
  EXTRACTING: '문서 읽는 중...',
  SPLITTING: '회차 나누는 중...',
  REFINING: '원문 정리하는 중...',
};

/** 3.2 카드와 같은 자리에 둔다. 1회차에는 "범위를 찾는 중…"을 보인다(Figma 1198:46790). */
const SKELETON_COUNT = 3;

// 카드마다 깜빡임을 0.2초씩 앞당긴다(Figma 모션 1198:46861·46924의 시작 투명도).
const PULSE_DELAYS = ['', '[animation-delay:-1s]', '[animation-delay:-0.8s]'] as const;

const Bar = ({ className, delay }: { className: string; delay: string }) => (
  <div
    aria-hidden
    className={cn(
      'max-w-full bg-subtle animate-skeleton-pulse motion-reduce:animate-none',
      delay,
      className,
    )}
  />
);

const SkeletonCard = ({ index }: { index: number }) => {
  const first = index === 0;
  const delay = PULSE_DELAYS[index % PULSE_DELAYS.length];
  return (
    <li
      className={cn(
        'flex min-h-[140px] items-center gap-8 rounded-20 bg-default px-8 py-7',
        first ? 'border-[1.5px] border-orange-150' : 'border border-default',
      )}
    >
      <div className="flex min-w-0 flex-1 flex-col items-start gap-2.5">
        {first ? (
          <div className="flex items-center gap-3">
            <span className="shrink-0 rounded-full bg-brand-light px-2.5 py-1 whitespace-nowrap text-caption-14 font-medium text-brand">
              1회차
            </span>
            <span className="animate-skeleton-pulse text-caption-14 whitespace-nowrap font-medium text-brand-soft motion-reduce:animate-none">
              범위를 찾는 중…
            </span>
          </div>
        ) : (
          <Bar delay={delay} className="h-[22px] w-16 rounded-12" />
        )}
        <Bar delay={delay} className={cn('h-6 rounded-12', first ? 'w-[260px]' : 'w-[220px]')} />
        <Bar delay={delay} className={cn('h-3.5 rounded-8', first ? 'w-[200px]' : 'w-40')} />
      </div>
      {/* 좁은 화면에서는 오른쪽 자리(학습 단계)를 숨겨 왼쪽 정보가 줄어들지 않게 한다. */}
      <div className="hidden shrink-0 items-center gap-1.5 sm:flex">
        <Bar delay={delay} className="h-[26px] w-16 rounded-12" />
        <Bar delay={delay} className="h-[26px] w-10 rounded-12" />
        <Bar delay={delay} className="h-[26px] w-10 rounded-12" />
      </div>
    </li>
  );
};

type SplittingViewProps = {
  status?: MaterialStatus;
  /** 10초가 지나면 걸리는 시간을 알린다. */
  slow: boolean;
};

/** 3.1 회차 나누는 중(Figma 1198:46764). 나누는 동안 두 버튼은 누를 수 없다. */
export const SplittingView = ({ status, slow }: SplittingViewProps) => {
  const label = (status && PROGRESS_LABEL[status]) ?? PROGRESS_LABEL.SPLITTING;
  return (
    <>
      <SplitTop
        title="자료를 회차로 나누는 중이에요"
        description="타닥이 자료를 읽고 흐름에 맞춰 회차를 나누고 있어요."
        actions={
          <>
            {/* Figma는 꺼진 버튼에 회색 스피너와 Border/Strong 테두리를 둔다. */}
            <Button variant="secondary" disabled loading className="disabled:border-strong">
              전체 다시 나누기
            </Button>
            <Button variant="secondary" disabled loading className="disabled:border-strong">
              이대로 시작하기
            </Button>
          </>
        }
      />
      <div className="flex flex-wrap items-center gap-4">
        <div
          role="progressbar"
          aria-label={label}
          className="h-2 w-80 overflow-hidden rounded-4 bg-(--border-color-default)"
        >
          <div className="h-full w-[35%] animate-split-progress rounded-4 bg-brand motion-reduce:w-1/2 motion-reduce:animate-none" />
        </div>
        <p aria-live="polite" className="text-caption-16 font-semibold text-brand">
          {label}
        </p>
        {/* live 영역은 처음부터 두고 문구만 바꿔야 스크린리더가 읽는다. */}
        <p aria-live="polite" className="text-caption-16 font-semibold text-tertiary">
          {slow && '보통 1~2분 걸려요'}
        </p>
      </div>
      <ul aria-label="회차를 찾는 중" className="flex flex-col gap-5">
        {Array.from({ length: SKELETON_COUNT }, (_, i) => (
          <SkeletonCard key={i} index={i} />
        ))}
      </ul>
    </>
  );
};
