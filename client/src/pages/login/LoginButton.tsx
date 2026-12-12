import type { ComponentPropsWithoutRef, ReactNode } from 'react';

import { cn } from '@/shared/lib/cn';

type LoginButtonProps = Omit<ComponentPropsWithoutRef<'button'>, 'type'> & {
  icon: ReactNode;
};

export const LoginButton = ({ icon, children, className, ...props }: LoginButtonProps) => (
  <button
    type="button"
    className={cn(
      'flex h-15 items-center gap-3 rounded-20 bg-gray-100 px-16 text-body-24 font-bold text-primary',
      className,
    )}
    {...props}
  >
    <span aria-hidden="true" className="flex size-6 items-center justify-center">
      {icon}
    </span>
    {children}
  </button>
);
