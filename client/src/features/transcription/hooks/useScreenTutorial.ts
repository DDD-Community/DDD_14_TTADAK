import { type RefObject, useState } from 'react';

import { hasSeenTutorial, markTutorialSeen } from '@/shared/lib/tutorialSeen';
import type { TutorialOverlayProps, TutorialStep } from '@/shared/ui';

/** 안내 한 쪽. 강조할 요소는 화면 부품의 `data-tutorial` 이름으로 가리켜, 부품 자리가 바뀌어도 안내가 따라간다 */
export type TutorialPage = {
  /** 가운데 버튼 글자 */
  actionLabel: string;
  /** 가운데 버튼을 놓을 요소의 `data-tutorial` 이름 */
  actionTarget: string;
  steps: (Omit<TutorialStep, 'target'> & { target: string })[];
};

/** 화면 하나의 처음 안내 내용. 첫 쪽과, 있으면 이어 보일 쪽들 */
export type ScreenTutorial<Preview> = TutorialPage & {
  /** 스크린리더가 읽을 이름 */
  label: string;
  /** 첫 쪽을 닫으면 차례로 보일 쪽(예: 백지 0.2.2.3.1.2 힌트 창 안내). 마지막 쪽을 닫아야 끝난다 */
  morePages?: TutorialPage[];
  /** 안내가 떠 있는 동안 뒤 화면에 보일 고정 예시. 판 모양을 아는 화면이 그린다 */
  preview: Preview;
};

type Options = {
  tutorial: ScreenTutorial<unknown>;
  /** 본 적이 있는지 남길 이름. 화면마다 따로 둔다 */
  tutorialId: string;
  /** `data-tutorial` 요소를 찾을 범위 */
  rootRef: RefObject<HTMLElement | null>;
  /** 닫은 뒤 부른다. 예: 입력 칸에 포커스 */
  onClosed: () => void;
};

/**
 * 처음 안내를 열고 닫는다. 이 브라우저에서 닫은 적이 없으면 들어올 때 열려 있다.
 * 쪽이 여럿이면 닫을 때마다 다음 쪽을 보이고(`page`, 0부터), 마지막 쪽을 닫으면 본 것으로 남긴다.
 * 쪽이 여럿이면 안내에 꼭 `key={page}`를 준다. 안내는 열 때만 강조 칸 자리를 재므로, 새로 그려야 새 쪽 자리를 재고 카드도 다시 떠오른다
 */
export function useScreenTutorial({ tutorial, tutorialId, rootRef, onClosed }: Options) {
  const [open, setOpen] = useState(() => !hasSeenTutorial(tutorialId));
  const [page, setPage] = useState(0);
  const pages = [tutorial, ...(tutorial.morePages ?? [])];
  const shown = pages[page];
  const target = (name: string) => () =>
    rootRef.current?.querySelector(`[data-tutorial="${name}"]`) ?? null;

  const overlayProps: TutorialOverlayProps = {
    open,
    label: tutorial.label,
    actionLabel: shown.actionLabel,
    actionTarget: target(shown.actionTarget),
    steps: shown.steps.map((step) => ({ ...step, target: target(step.target) })),
    onClose: () => {
      if (page < pages.length - 1) {
        setPage(page + 1);
        return;
      }
      markTutorialSeen(tutorialId);
      setOpen(false);
      onClosed();
    },
  };
  return { open, page, overlayProps };
}
