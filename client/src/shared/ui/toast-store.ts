import { create } from 'zustand';

export type ToastAction = {
  label: string;
  onClick: () => void;
};

export type ToastOptions = {
  message: string;
  /** 경고 토스트(빨강 + 경고 아이콘). 없으면 안내 토스트(주황). */
  warning?: boolean;
  /** "되돌리기" 같은 버튼. 안내 토스트에 체크 아이콘·구분선과 함께 붙고, 한 번 누르면 토스트가 닫힌다. */
  action?: ToastAction;
  /** 자동으로 닫히기까지 ms. 기본은 3초, action이 있으면 5초. */
  duration?: number;
};

export type ToastItem = ToastOptions & { id: number; duration: number };

type ToastState = {
  toasts: ToastItem[];
  show: (options: ToastOptions) => number;
  dismiss: (id: number) => void;
};

const DEFAULT_DURATION = 3000;
const ACTION_DURATION = 5000;
// 화면에 한꺼번에 쌓이는 토스트 수. 넘치면 오래된 것부터 뺀다.
const MAX_TOASTS = 3;

let nextId = 1;

export const useToastStore = create<ToastState>((set) => ({
  toasts: [],
  show: (options) => {
    const id = nextId++;
    const duration = options.duration ?? (options.action ? ACTION_DURATION : DEFAULT_DURATION);
    set((state) => ({
      toasts: [...state.toasts, { ...options, id, duration }].slice(-MAX_TOASTS),
    }));
    return id;
  },
  dismiss: (id) => set((state) => ({ toasts: state.toasts.filter((t) => t.id !== id) })),
}));

/** 토스트를 띄운다. 앱에 <Toaster />가 한 번 있어야 보인다. 닫을 때 쓸 id를 돌려준다. */
export const toast = (options: ToastOptions) => useToastStore.getState().show(options);

/** toast()가 돌려준 id의 토스트를 닫는다. 이미 닫혔으면 아무 일도 없다. */
export const dismissToast = (id: number) => useToastStore.getState().dismiss(id);
