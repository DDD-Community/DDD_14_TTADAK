import type { ComponentProps, ReactNode } from 'react';

import { cn } from '@/shared/lib/cn';

export type StateViewProps = Omit<ComponentProps<'div'>, 'title'> & {
  icon: ReactNode;
  title: ReactNode;
  description?: ReactNode;
  /** 아래 버튼이나 링크 */
  action?: ReactNode;
};

/** 빈 화면·조회 실패처럼 내용 대신 보여 주는 안내. 남은 높이의 가운데에 쌓는다. 아이콘·글·버튼 사이는 24px, 제목과 설명 사이는 8px. */
export const StateView = ({
  icon,
  title,
  description,
  action,
  className,
  ...props
}: StateViewProps) => (
  <div
    className={cn('flex flex-1 flex-col items-center justify-center gap-6 text-center', className)}
    {...props}
  >
    {icon}
    <div className="flex flex-col gap-2">
      <h2 className="text-heading-32 font-bold text-balance text-primary">{title}</h2>
      {description && <p className="text-caption-16 font-medium text-secondary">{description}</p>}
    </div>
    {action}
  </div>
);
