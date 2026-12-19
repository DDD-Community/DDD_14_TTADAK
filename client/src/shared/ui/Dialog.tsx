import { useEffect, useId, useRef, type ReactNode } from 'react';

import { cn } from '@/shared/lib/cn';
import { Button } from '@/shared/ui/Button';

export type DialogProps = {
  open: boolean;
  /** ESC, 취소 버튼, 뒤 배경 클릭으로 닫힐 때 false로 부른다. */
  onOpenChange: (open: boolean) => void;
  title: string;
  description?: ReactNode;
  /** 제목 위 그림. Figma 확인 창의 원형 아이콘 자리이고, 색과 바탕은 쓰는 곳이 정한다. */
  icon?: ReactNode;
  /** 제목·설명과 버튼 사이에 넣을 내용 (예: 닉네임 입력 칸) */
  children?: ReactNode;
  confirmLabel: string;
  cancelLabel?: string;
  /**
   * 취소 버튼만 눌렀을 때 부른다. 주면 창을 닫지 않으니 닫기도 여기서 한다.
   * ESC·배경 클릭과 다른 일을 해야 할 때 쓴다(예: 나가기 확인 창의 왼쪽 버튼이 나가기).
   */
  onCancelClick?: () => void;
  onConfirm: () => void;
  /** 지우기·탈퇴처럼 되돌릴 수 없는 확인이면 확인 버튼을 빨간색으로 그린다. */
  destructive?: boolean;
  /** 확인 처리 중. 확인 버튼에 스피너를 보여 주고, 끝날 때까지 ESC·취소·배경 클릭으로 닫지 않는다. */
  confirmLoading?: boolean;
  confirmDisabled?: boolean;
  className?: string;
};

/**
 * 확인 창. Figma 화면 페이지의 "확인 모달"(1165:14508)을 따른다.
 * 네이티브 <dialog>의 showModal()이 포커스 가두기, 뒤 화면 비활성(inert), ESC 닫기를 맡는다.
 */
export const Dialog = ({
  open,
  onOpenChange,
  title,
  description,
  icon,
  children,
  confirmLabel,
  cancelLabel = '취소',
  onCancelClick,
  onConfirm,
  destructive = false,
  confirmLoading = false,
  confirmDisabled = false,
  className,
}: DialogProps) => {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const descriptionId = useId();

  const requestClose = () => {
    if (!confirmLoading) onOpenChange(false);
  };

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  return (
    <dialog
      ref={ref}
      aria-labelledby={titleId}
      aria-describedby={description ? descriptionId : undefined}
      // ESC는 브라우저가 cancel 이벤트를 보낸다. 직접 닫지 않고 부모 state를 바꿔 닫는다(처리 중이면 막는다).
      onCancel={(event) => {
        event.preventDefault();
        requestClose();
      }}
      // 그 밖의 이유로 닫혀도 부모 state를 맞춘다.
      onClose={() => {
        if (open) onOpenChange(false);
      }}
      // 뒤 배경(::backdrop)을 누르면 dialog 자신이 target이 된다. 창 안 여백을 누른 것과 구분하려고 좌표를 본다.
      onClick={(event) => {
        if (event.target !== event.currentTarget) return;
        const rect = event.currentTarget.getBoundingClientRect();
        const inside =
          event.clientX >= rect.left &&
          event.clientX <= rect.right &&
          event.clientY >= rect.top &&
          event.clientY <= rect.bottom;
        if (!inside) requestClose();
      }}
      className={cn(
        'm-auto w-[440px] max-w-[calc(100%-40px)] flex-col gap-6 rounded-24 bg-default p-8 text-primary shadow-dialog open:flex backdrop:bg-pure-black/60 backdrop:backdrop-blur-[10px]',
        className,
      )}
    >
      <div className="flex flex-col items-center gap-2 text-center">
        {icon && <div className="mb-2">{icon}</div>}
        <h2 id={titleId} className="text-body-24 font-bold">
          {title}
        </h2>
        {description && (
          <div id={descriptionId} className="text-caption-16 font-medium break-keep text-secondary">
            {description}
          </div>
        )}
      </div>
      {children}
      <div className="flex gap-3">
        <Button
          variant="secondary"
          className="flex-1"
          disabled={confirmLoading}
          onClick={onCancelClick ?? requestClose}
        >
          {cancelLabel}
        </Button>
        <Button
          variant={destructive ? 'destructive' : 'primary'}
          className="flex-1"
          loading={confirmLoading}
          disabled={confirmDisabled}
          onClick={onConfirm}
        >
          {confirmLabel}
        </Button>
      </div>
    </dialog>
  );
};
