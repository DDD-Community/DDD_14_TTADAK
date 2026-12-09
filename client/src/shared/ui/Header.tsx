import type { ReactNode } from 'react';

import iconFolder from '@/shared/assets/icon-folder.svg';
import logoSymbol from '@/shared/assets/logo-symbol.svg';
import logoWordmark from '@/shared/assets/logo-tadak-wordmark.svg';
import { cn } from '@/shared/lib/cn';
import { Button } from '@/shared/ui/Button';
import { Icon } from '@/shared/ui/Icon';

export type HeaderLinkProps = {
  href: string;
  className: string;
  'aria-label'?: string;
  'aria-current'?: 'page';
  children: ReactNode;
};

export type HeaderProps = {
  /** 로그인했는지. 로그인 후에는 "내 자료" 메뉴와 로그아웃 버튼을, 전에는 로그인 버튼을 보여 준다. */
  loggedIn: boolean;
  /** 지금 "내 자료" 화면인지. 탭 아래 밑줄을 그린다. */
  myMaterialsActive?: boolean;
  homeHref?: string;
  myMaterialsHref?: string;
  onLoginClick?: () => void;
  onLogoutClick?: () => void;
  /** 로그인·로그아웃 버튼 왼쪽에 넣을 내용 (예: 따라쓰기·빈칸·백지 학습 단계 탭) */
  trailing?: ReactNode;
  /** 링크를 그리는 방법. 라우터가 들어오면 라우터 Link를 넘긴다. 기본은 <a>. */
  renderLink?: (props: HeaderLinkProps) => ReactNode;
  className?: string;
};

const defaultRenderLink = ({ children, ...props }: HeaderLinkProps) => <a {...props}>{children}</a>;

const FOCUS = 'outline-none focus-visible:ring-3 focus-visible:ring-accent';

/** 공통 헤더. Figma 컴포넌트 "헤더/기본"(753:1793, 12/8 수정)의 로그인 전·후. 좌우 여백 165(1920 기준)는 가운데 1630 폭에 안쪽 20을 두어 맞춘다. */
export const Header = ({
  loggedIn,
  myMaterialsActive = false,
  homeHref = '/',
  myMaterialsHref = '/',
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

      {loggedIn && (
        <nav aria-label="주 메뉴" className="flex h-full items-end">
          {renderLink({
            href: myMaterialsHref,
            'aria-current': myMaterialsActive ? 'page' : undefined,
            className: cn(
              'relative flex h-13 flex-col items-center rounded-8 px-3 pt-0 text-title-20 font-bold text-primary',
              FOCUS,
            ),
            children: (
              <>
                <span className="flex items-center gap-1.5">
                  <Icon src={iconFolder} className="size-6.25 text-primary" />내 자료
                </span>
                {myMaterialsActive && (
                  <span
                    aria-hidden
                    className="absolute inset-x-0 bottom-0 h-0.75 rounded-2 bg-(--text-color-primary)"
                  />
                )}
              </>
            ),
          })}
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
