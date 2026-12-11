import type { ReactNode } from 'react';
import { create } from 'zustand';

export type DialogOptions = {
  title: string;
  description?: ReactNode;
  /** 제목 위 그림(Dialog의 icon). */
  icon?: ReactNode;
  confirmLabel: string;
  cancelLabel?: string;
  /** 되돌리기 어려운 확인이면 확인 버튼을 빨간색으로 그린다. */
  destructive?: boolean;
  /**
   * 확인을 누르면 부른다. Promise를 돌려주면 끝날 때까지 확인 버튼이 로딩이 되고
   * 닫기를 막는다. 성공하면 닫고, 실패하면(reject) 창을 열어 둔다.
   */
  onConfirm?: () => void | Promise<unknown>;
  /** 취소·ESC·배경 클릭으로 닫힐 때 부른다. */
  onCancel?: () => void;
};

type OpenDialog = DialogOptions & { id: number; resolve: (confirmed: boolean) => void };

type DialogState = {
  current: OpenDialog | null;
  open: (options: DialogOptions) => Promise<boolean>;
  settle: (id: number, confirmed: boolean) => void;
};

let nextId = 1;

export const useDialogStore = create<DialogState>((set, get) => ({
  current: null,
  open: (options) =>
    new Promise<boolean>((resolve) => {
      // 화면에는 하나만 띄운다. 이미 열린 창이 있으면 취소로 끝내고 바꾼다.
      const previous = get().current;
      if (previous) {
        previous.onCancel?.();
        previous.resolve(false);
      }
      set({ current: { ...options, id: nextId++, resolve } });
    }),
  settle: (id, confirmed) => {
    const { current } = get();
    if (!current || current.id !== id) return;
    current.resolve(confirmed);
    set({ current: null });
  },
}));

/**
 * 확인 창을 띄운다. 앱에 <DialogHost />가 한 번 있어야 보인다.
 * 확인으로 닫히면 true, 취소로 닫히면 false로 끝나는 Promise를 돌려준다.
 * 입력 칸이 들어가는 창(닉네임 바꾸기 등)은 state가 필요하니 선언형 <Dialog>를 쓴다.
 */
export const dialog = (options: DialogOptions) => useDialogStore.getState().open(options);
