import type { ReactNode } from 'react';

import { cn } from '@/shared/lib/cn';

export type UploadBottomBarProps = {
  /** 왼쪽 안내 문구. Figma 2.2.1 "파일 5개를 넣었어요" */
  message: string;
  /** 오른쪽 버튼 */
  action: ReactNode;
  /** false면 아래로 내려 숨긴다. 숨긴 동안에는 키보드로도 닿지 않는다. */
  visible: boolean;
};

/**
 * 화면 아래에 붙는 하단 바. Figma "하단 바"(1303:6941): 높이 96, 위 테두리 1, 흰 배경, 안쪽은 본문과 같은 792 폭.
 * 나타날 때는 아래에서 올라온다(slide-up 0.3s ease-out, Figma 메모 1234:22565).
 */
export const UploadBottomBar = ({ message, action, visible }: UploadBottomBarProps) => (
  <div
    inert={!visible}
    className={cn(
      'fixed inset-x-0 bottom-0 h-24 border-t border-default bg-default transition-transform duration-300 ease-out motion-reduce:transition-none',
      visible ? 'translate-y-0' : 'translate-y-full',
    )}
  >
    <div className="mx-auto flex h-full w-full max-w-[832px] items-center justify-between px-5">
      <p className="text-caption-16 font-medium text-secondary">{message}</p>
      {action}
    </div>
  </div>
);
