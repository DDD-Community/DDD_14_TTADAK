import { Link } from '@tanstack/react-router';

import iconFolder from '@/shared/assets/icon-folder.svg';
import { Header, type HeaderLinkProps, Icon } from '@/shared/ui';

const renderLink = ({ href, children, ...props }: HeaderLinkProps) => (
  <Link to={href} {...props}>
    {children}
  </Link>
);

/**
 * 로그인한 화면의 헤더. 자료 넣기·회차 구분은 Figma에서 내 자료 탭 아래라 밑줄을 그린다.
 * TODO(#64): 로그아웃 버튼을 연결한다.
 * TODO(#65): 내 자료 경로로 바꾸고, 다른 경로를 가리키는 링크에 aria-current가 붙지 않게 한다.
 */
export const AppHeader = () => (
  <Header
    loggedIn
    renderLink={renderLink}
    tabs={[
      {
        key: 'materials',
        label: '내 자료',
        href: '/',
        icon: <Icon src={iconFolder} className="size-6.25" />,
        active: true,
      },
    ]}
  />
);
