import type { ReactNode } from 'react';

import type { MaterialCardState, MaterialCardView } from '@/features/material';
import iconCircleAlert from '@/shared/assets/icon-circle-alert.svg';
import spinnerGray from '@/shared/assets/spinner-gray.svg';
import { Button, DropdownMenu, Icon, ProgressBar, type ButtonVariant } from '@/shared/ui';

import { MaterialCard } from '@/pages/home/components/MaterialCard';

export type MaterialCardItemProps = {
  title: string;
  view: MaterialCardView;
  active: boolean;
  onAction: () => void;
  /** 카드를 눌러 고른다. 처리 중 카드는 고를 수 없다(HOM-06). */
  onSelect: () => void;
  onRename: () => void;
  onDelete: () => void;
};

const META_ICON: Partial<Record<MaterialCardState, { className: string; icon: ReactNode }>> = {
  processing: {
    className: 'text-brand',
    icon: <Icon src={spinnerGray} className="size-4.5 animate-spin motion-reduce:animate-none" />,
  },
  failed: {
    className: 'text-error',
    icon: <Icon src={iconCircleAlert} className="size-4.5" />,
  },
};

const actionVariant = (state: MaterialCardState, active: boolean): ButtonVariant => {
  if (state === 'restart') return 'text';
  if (state === 'processing' || active) return 'primary';
  return 'secondary';
};

/** 카드 내용(view)을 MaterialCard 자리에 맞는 요소로 바꾼다. */
export const MaterialCardItem = ({
  title,
  view,
  active,
  onAction,
  onSelect,
  onRename,
  onDelete,
}: MaterialCardItemProps) => {
  const metaStyle = META_ICON[view.state];

  return (
    <MaterialCard
      title={title}
      active={active}
      onSelect={view.state === 'processing' ? undefined : onSelect}
      meta={
        view.meta &&
        (metaStyle ? (
          <span className={`inline-flex items-center gap-1.5 ${metaStyle.className}`}>
            {metaStyle.icon}
            {view.meta}
          </span>
        ) : (
          view.meta
        ))
      }
      progress={
        view.progress ? (
          <ProgressBar
            value={view.progress.value}
            max={view.progress.max}
            label={view.progressStartLabel ?? title}
          />
        ) : (
          // 처리 중에는 진행 값이 없어 빈 트랙만 그린다(스크린리더에 0%로 읽히지 않게 장식으로).
          view.state === 'processing' && (
            <div aria-hidden className="h-1.5 w-full rounded-3 bg-gray-150" />
          )
        )
      }
      progressStartLabel={view.progressStartLabel}
      progressEndLabel={view.progressEndLabel}
      action={
        <Button
          variant={actionVariant(view.state, active)}
          disabled={view.actionDisabled}
          loading={view.state === 'processing'}
          onClick={onAction}
        >
          {view.actionLabel}
        </Button>
      }
      menu={
        view.showMenu && (
          <DropdownMenu
            label={`${title} 더보기`}
            items={[
              { label: '이름 바꾸기', onSelect: onRename },
              { label: '삭제', onSelect: onDelete, destructive: true },
            ]}
          />
        )
      }
    />
  );
};
