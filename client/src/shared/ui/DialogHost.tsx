import { useState } from 'react';

import { Dialog } from '@/shared/ui/Dialog';
import { useDialogStore } from '@/shared/ui/dialog-store';

/** dialog()로 띄운 확인 창을 그리는 자리. 앱 루트에 한 번 둔다. */
export const DialogHost = () => {
  const current = useDialogStore((state) => state.current);
  const settle = useDialogStore((state) => state.settle);
  const [loading, setLoading] = useState(false);

  if (!current) return null;

  const cancel = () => {
    current.onCancel?.();
    settle(current.id, false);
  };

  const confirm = async () => {
    const result = current.onConfirm?.();
    if (!(result instanceof Promise)) {
      settle(current.id, true);
      return;
    }
    setLoading(true);
    try {
      await result;
      settle(current.id, true);
    } catch {
      // 실패하면 창을 열어 둔다. 오류 안내는 onConfirm 쪽에서 토스트 등으로 한다.
    } finally {
      setLoading(false);
    }
  };

  return (
    <Dialog
      key={current.id}
      open
      onOpenChange={(open) => {
        if (!open) cancel();
      }}
      title={current.title}
      description={current.description}
      icon={current.icon}
      confirmLabel={current.confirmLabel}
      cancelLabel={current.cancelLabel}
      destructive={current.destructive}
      confirmLoading={loading}
      onConfirm={() => {
        void confirm();
      }}
    />
  );
};
