import type { ReactNode } from 'react';

import logoSymbol from '@/shared/assets/logo-symbol.svg';
import logoWordmark from '@/shared/assets/logo-tadak-wordmark.svg';
import { cn } from '@/shared/lib/cn';
import { Button } from '@/shared/ui/Button';

export type HeaderLinkProps = {
  href: string;
  className: string;
  'aria-label'?: string;
  'aria-current'?: 'page';
  children: ReactNode;
};

export type HeaderNavItem = {
  key: string;
  label: ReactNode;
  href: string;
  /** 글자 앞 25px 아이콘 (예: <Icon src={iconFolder} />) */
  icon?: ReactNode;
  /**
   * 지금 화면인지. aria-current="page"로 넘기고, 밑줄은 aria-current로 그린다.
   * 라우터 Link처럼 aria-current를 스스로 붙이는 renderLink를 쓰면 넘기지 않아도 된다.
   */
  active?: boolean;
};

export type HeaderProps = {
  /** 로고 오른쪽 탭. 로그인 여부 등으로 무엇을 보일지는 Header 밖에서 정한다. */
  tabs?: HeaderNavItem[];
  /** 로그인했는지. 오른쪽 버튼을 로그아웃/로그인으로 바꾼다. */
  loggedIn: boolean;
  homeHref?: string;
  onLoginClick?: () => void;
  onLogoutClick?: () => void;
  /** 로그인·로그아웃 버튼 왼쪽에 넣을 내용 (예: 따라쓰기·빈칸·백지 학습 단계 탭) */
  trailing?: ReactNode;
  /** 링크를 그리는 방법. 라우터 Link를 넘긴다. 기본은 <a>. */
  renderLink?: (props: HeaderLinkProps) => ReactNode;
  className?: string;
};

const defaultRenderLink = ({ children, ...props }: HeaderLinkProps) => <a {...props}>{children}</a>;

const FOCUS = 'outline-none focus-visible:ring-3 focus-visible:ring-accent';

// 지금 화면 탭 밑줄. Figma "현재 페이지" 3px, 헤더 아래 선에 붙는다.
const ACTIVE_UNDERLINE =
  'aria-[current=page]:after:absolute aria-[current=page]:after:inset-x-0 aria-[current=page]:after:bottom-0 aria-[current=page]:after:h-0.75 aria-[current=page]:after:rounded-2 aria-[current=page]:after:bg-(--text-color-primary)';

/** 공통 헤더. Figma 컴포넌트 "헤더/기본"(753:1793, 12/8 수정). 좌우 여백 165(1920 기준)는 가운데 1630 폭에 안쪽 20을 두어 맞춘다. */
export const Header = ({
  tabs = [],
  loggedIn,
  homeHref = '/',
  onLoginClick,
  onLogoutClick,
  trailing,
  renderLink = defaultRenderLink,
  className,
}: HeaderProps) => (
  <header className={cn('h-20 border-b border-default bg-default', className)}>
    <div className="mx-auto flex h-full max-w-[1630px] items-center gap-5 px-5 md:gap-[35px]">
      {renderLink({
        href: homeHref,
        'aria-label': '타닥 홈',
        className: cn('flex shrink-0 items-center gap-1.5 rounded-8', FOCUS),
        children: (
          <>
            <img src={logoSymbol} alt="" width={50} height={50} className="size-12.5" />
            <img
              src={logoWordmark}
              alt=""
              width={181}
              height={45}
              className="hidden h-[21.6px] w-auto sm:block"
            />
          </>
        ),
      })}

      {tabs.length > 0 && (
        <nav aria-label="주 메뉴" className="flex h-full items-end">
          {tabs.map((tab) => (
            <span key={tab.key} className="contents">
              {renderLink({
                href: tab.href,
                'aria-current': tab.active ? 'page' : undefined,
                className: cn(
                  'relative flex h-13 items-start rounded-8 px-3 text-title-20 font-bold text-primary',
                  ACTIVE_UNDERLINE,
                  FOCUS,
                ),
                children: (
                  <span className="flex items-center gap-1.5">
                    {tab.icon}
                    {tab.label}
                  </span>
                ),
              })}
            </span>
          ))}
        </nav>
      )}

      <div className="ml-auto flex items-center gap-10">
        {trailing}
        {loggedIn ? (
          <Button variant="outline" size="sm" onClick={onLogoutClick}>
            로그아웃
          </Button>
        ) : (
          <Button variant="outline" size="sm" onClick={onLoginClick}>
            로그인
          </Button>
        )}
      </div>
    </div>
  </header>
);
