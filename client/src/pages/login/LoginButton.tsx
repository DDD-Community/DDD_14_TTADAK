import type { ComponentPropsWithoutRef, ReactNode } from 'react';

type LoginButtonProps = Omit<ComponentPropsWithoutRef<'button'>, 'type'> & {
  icon: ReactNode;
};

export const LoginButton = ({ icon, children, ...props }: LoginButtonProps) => (
  <button type="button" {...props}>
    <span aria-hidden="true">{icon}</span>
    {children}
  </button>
);
