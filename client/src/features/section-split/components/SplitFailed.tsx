import type { CSSProperties, ReactNode } from 'react';

import illustSplitFailed from '@/shared/assets/illust-split-failed.png';
import { Button } from '@/shared/ui';

export type SplitFailedProps = {
  /** 나누지 않고 시작(NONE). */
  onStartWhole: () => void;
  /** 다시 나누기(AUTO). */
  onRetry: () => void;
  /** 내 자료로 돌아가기. 링크 자리라 쓰는 곳이 그린다. */
  backLink: ReactNode;
  /** 요청 중인 버튼. 그 버튼에 스피너를 보이고 다른 버튼을 막는다. */
  pending?: 'whole' | 'retry';
};

/** Figma 3.3의 차례(2초 타임라인의 시작 시각)대로 하나씩 올라온다. */
const rise = (delay: number): CSSProperties => ({ animationDelay: `${delay}s` });
const RISE = 'animate-rise motion-reduce:animate-none';

const REASONS = [
  '스캔한 쪽이 흐리거나 기울어져 글자를 읽기 어려워요',
  '목차나 단원 제목 없이 글만 이어져 있어요',
  '표·그림이 많아 본문이 적어요',
];

/**
 * 회차 나누기 실패(위키 3.3, Figma 1198:46689). 문구는 Figma 그대로다(12/10 PM).
 * 원문은 남아 있어 다시 나누거나 자료 전체를 1회차로 만들 수 있다(LOG-502).
 */
export const SplitFailed = ({ onStartWhole, onRetry, backLink, pending }: SplitFailedProps) => (
  <div className="flex flex-col items-center gap-3.5 pt-10 text-center">
    <img
      src={illustSplitFailed}
      alt=""
      width={180}
      height={164}
      className="animate-pop-shake motion-reduce:animate-none"
    />
    <h1
      className={`mt-1 text-heading-40 font-bold break-keep text-primary ${RISE}`}
      style={rise(0.15)}
    >
      회차를 나누지 못했어요
    </h1>
    <p className={`text-caption-18 font-bold break-keep text-gray-600 ${RISE}`} style={rise(0.23)}>
      원문은 그대로 있어요. 다시 나누거나, 나누지 않고 시작할 수 있어요.
    </p>
    <div
      className={`mt-3 flex w-140 max-w-full flex-col items-start gap-1.5 rounded-16 bg-gray-50 px-6 py-4 text-left text-caption-14 font-semibold ${RISE}`}
      style={rise(0.36)}
    >
      <p className="text-gray-600">이럴 때 자주 생겨요</p>
      <ul className="flex flex-col gap-1.5 text-tertiary">
        {REASONS.map((reason) => (
          <li key={reason}>· {reason}</li>
        ))}
      </ul>
    </div>
    <div className={`mt-3 flex flex-wrap justify-center gap-3 ${RISE}`} style={rise(0.5)}>
      <Button
        variant="secondary"
        loading={pending === 'whole'}
        disabled={pending === 'retry'}
        onClick={onStartWhole}
      >
        나누지 않고 시작
      </Button>
      <Button loading={pending === 'retry'} disabled={pending === 'whole'} onClick={onRetry}>
        다시 나누기
      </Button>
    </div>
    <div className={RISE} style={rise(0.59)}>
      {backLink}
    </div>
  </div>
);
