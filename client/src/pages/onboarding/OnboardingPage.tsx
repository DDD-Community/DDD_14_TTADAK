import { Link } from '@tanstack/react-router';

import { GuestHeader } from '@/pages/app-header/GuestHeader';
import heroIllust from '@/shared/assets/illust-home-hero.svg';
import wordmark from '@/shared/assets/logo-wordmark.svg';
import { cn } from '@/shared/lib/cn';
import { buttonClassName } from '@/shared/ui';

// Figma 0.1: 두 버튼 모두 230×60, Title/20 Bold. 샘플 버튼은 검정 바탕이라 공통 버튼 변형에 없어 색만 바꾼다.
const CTA = cn(buttonClassName(), 'h-15 w-57.5 text-title-20 font-bold');

/**
 * 시작 화면(Figma 0.1 시작화면, 위키 SCR-ENT-01). 로그인하지 않은 사람이 처음 보는 화면이다.
 * 왼쪽에 소개 문구와 버튼, 오른쪽 절반에 그림(961×507)을 화면 끝에 붙여 둔다.
 * 1920 기준 왼쪽 여백 220, 그림은 가운데(960)부터 시작한다. 본문은 Figma처럼 가운데보다 조금 위(약 20)에 둔다. 좁은 화면(md 미만)에서는 그림을 숨긴다.
 */
export const OnboardingPage = () => (
  <div className="min-h-dvh overflow-x-hidden bg-default">
    <GuestHeader />
    <main className="flex min-h-[calc(100dvh-80px)] items-center pt-15 pb-24">
      <section className="flex w-full flex-col items-start px-5 md:w-1/2 md:pr-5 md:pl-[11.46%]">
        <img src={wordmark} alt="타닥" width={181} height={45} />
        <h1 className="mt-9 text-heading-48 font-bold break-keep text-primary">
          내 자료로 노트 만들기
        </h1>
        <p className="mt-12 text-title-20 font-medium break-keep text-primary">
          PDF나 정리한 글을 넣으면 AI가 회차로 나누고,
          <br />
          따라 쓰기 → 빈칸 → 백지 순서로 외워요.
        </p>
        <div className="mt-16 flex flex-wrap gap-7.5">
          <Link
            to="/sample/trace"
            className={cn(
              CTA,
              // hover·pressed 색은 Figma에 없어 바탕을 그대로 둔다(눌림 이동만 남는다)
              'bg-pure-black not-disabled:hover:bg-pure-black not-disabled:active:bg-pure-black',
            )}
          >
            샘플로 체험하기
          </Link>
          {/* 자료를 넣으려면 로그인해야 한다(UPL-14). 로그인하지 않았으면 가드가 로그인 뒤 자료 넣기로 돌려보낸다 */}
          <Link to="/upload" className={CTA}>
            내 자료로 시작하기
          </Link>
        </div>
      </section>
      <img
        src={heroIllust}
        alt=""
        width={961}
        height={507}
        className="hidden h-auto w-1/2 shrink-0 md:block"
      />
    </main>
  </div>
);
