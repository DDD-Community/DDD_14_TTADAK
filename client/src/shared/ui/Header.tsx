import type { ReactNode } from 'react';

import iconFolder from '@/shared/assets/icon-folder-sm.svg';
import logoAppIcon from '@/shared/assets/logo-app-icon.svg';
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

export type HeaderUser = {
  nickname: string;
  /** 없으면 회색 원 */
  profileImageUrl?: string;
};

export type HeaderProps = {
  /** 로그인 전이면 null */
  user: HeaderUser | null;
  /** 지금 "내 자료" 화면인지. 탭 아래 밑줄을 그린다. */
  myMaterialsActive?: boolean;
  homeHref?: string;
  myMaterialsHref?: string;
  onLoginClick?: () => void;
  onProfileClick?: () => void;
  /** 닉네임 왼쪽에 넣을 내용 (예: 학습 단계 탭) */
  trailing?: ReactNode;
  /** 링크를 그리는 방법. 라우터가 들어오면 라우터 Link를 넘긴다. 기본은 <a>. */
  renderLink?: (props: HeaderLinkProps) => ReactNode;
  className?: string;
};

const defaultRenderLink = ({ children, ...props }: HeaderLinkProps) => <a {...props}>{children}</a>;

const FOCUS = 'outline-none focus-visible:ring-3 focus-visible:ring-accent';

/** 공통 헤더. Figma 컴포넌트 "헤더/기본"(753:1793)의 로그인 전·후. */
export const Header = ({
  user,
  myMaterialsActive = false,
  homeHref = '/',
  myMaterialsHref = '/',
  onLoginClick,
  onProfileClick,
  trailing,
  renderLink = defaultRenderLink,
  className,
}: HeaderProps) => (
  <header className={cn('h-20 border-b border-default bg-default', className)}>
    <div className="mx-auto flex h-full max-w-[1590px] items-center gap-5 px-5 md:gap-[35px]">
      {renderLink({
        href: homeHref,
        'aria-label': '타닥 홈',
        className: cn('flex shrink-0 items-center gap-1.5 rounded-8', FOCUS),
        children: (
          <>
            <img src={logoAppIcon} alt="" width={50} height={50} className="size-12.5" />
            <img
              src={logoWordmark}
              alt=""
              width={87}
              height={22}
              className="hidden h-[21.56px] w-auto sm:block"
            />
          </>
        ),
      })}

      {user && (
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
                  <img src={iconFolder} alt="" width={25} height={25} className="size-6.25" />내
                  자료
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

      <div className="ml-auto flex items-center gap-1.5">
        {trailing}
        {user ? (
          <button
            type="button"
            aria-label={`내 계정 (${user.nickname}님)`}
            className={cn('flex cursor-pointer items-center gap-1 rounded-full', FOCUS)}
            onClick={onProfileClick}
          >
            <span className="hidden py-1.5 pr-3.5 pl-3 text-caption-14 font-semibold text-tertiary sm:inline">
              {user.nickname}님
            </span>
            {user.profileImageUrl ? (
              <img
                src={user.profileImageUrl}
                alt=""
                width={36}
                height={36}
                className="size-9 rounded-full object-cover"
              />
            ) : (
              <span aria-hidden className="size-9 rounded-full bg-pure-black/30" />
            )}
          </button>
        ) : (
          <Button variant="outline" size="sm" onClick={onLoginClick}>
            로그인
          </Button>
        )}
      </div>
    </div>
  </header>
);
