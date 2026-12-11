import type { ReactNode } from 'react';

import type { SplitMethod } from '@/shared/api/generated/model';
import { Button } from '@/shared/ui';

const CAUSES = [
  '스캔한 쪽이 흐리거나 기울어져 글자를 읽기 어려워요',
  '목차나 단원 제목 없이 글만 이어져 있어요',
  '표·그림이 많아 본문이 적어요',
] as const;

type SplitFailedViewProps = {
  /** 다시 나누기는 AUTO, 나누지 않고 시작은 NONE을 보낸다(openapi `createSplit`). */
  onSplit: (method: SplitMethod) => void;
  /** 보내는 중인 방식. 그 버튼은 로딩, 다른 버튼은 누를 수 없다. */
  pendingMethod: SplitMethod | null;
  /** 내 자료로 돌아가는 링크 */
  backLink: ReactNode;
};

/** 3.3 회차 나누기 실패(Figma 1198:46689). 결과 검사에 실패했거나 2분이 넘었을 때 보인다. */
export const SplitFailedView = ({ onSplit, pendingMethod, backLink }: SplitFailedViewProps) => (
  <section className="flex flex-col items-center gap-3.5 py-24 text-center">
    {/* TODO(#108): Figma 그림 img-x-3d(1198:46708, 180×164 PNG)를 shared/assets에 넣고 이 자리에 둔다. */}
    <h1 className="mt-1 text-heading-40 font-bold text-primary">회차를 나누지 못했어요</h1>
    <p className="text-caption-18 font-bold text-gray-600">
      원문은 그대로 있어요. 다시 나누거나, 나누지 않고 시작할 수 있어요.
    </p>
    <div className="mt-3 flex w-[560px] max-w-full flex-col items-start gap-1.5 rounded-16 bg-gray-50 px-6 py-4 text-left text-caption-14 font-semibold">
      <p className="text-gray-600">이럴 때 자주 생겨요</p>
      <ul className="flex flex-col gap-1.5 text-tertiary">
        {CAUSES.map((cause) => (
          <li key={cause}>
            <span aria-hidden="true">· </span>
            {cause}
          </li>
        ))}
      </ul>
    </div>
    <div className="mt-3 flex flex-wrap justify-center gap-3">
      <Button
        variant="secondary"
        loading={pendingMethod === 'NONE'}
        disabled={pendingMethod === 'AUTO'}
        onClick={() => onSplit('NONE')}
      >
        나누지 않고 시작
      </Button>
      <Button
        loading={pendingMethod === 'AUTO'}
        disabled={pendingMethod === 'NONE'}
        onClick={() => onSplit('AUTO')}
      >
        다시 나누기
      </Button>
    </div>
    {backLink}
  </section>
);
