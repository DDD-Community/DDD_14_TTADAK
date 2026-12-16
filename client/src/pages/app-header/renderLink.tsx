import { Link } from '@tanstack/react-router';

import type { HeaderLinkProps } from '@/shared/ui';

/** Header의 링크를 라우터 Link로 그린다. */
export const renderLink = ({ href, children, ...props }: HeaderLinkProps) => (
  <Link to={href} {...props}>
    {children}
  </Link>
);
