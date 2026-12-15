import { Link, useNavigate } from '@tanstack/react-router';

import { useLogout } from '@/features/auth';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { Header, type HeaderLinkProps, Icon } from '@/shared/ui';

const renderLink = ({ href, children, ...props }: HeaderLinkProps) => (
  <Link to={href} {...props}>
    {children}
  </Link>
);

export type AppHeaderProps = {
  /** 따라쓰기·빈칸·백지 학습 단계 탭을 보인다. 회차 구분(Figma 3.x 헤더)에서 쓴다. */
  showSteps?: boolean;
  /** 지금 학습 단계. 주면 단계 탭을 보이고 그 단계를 보라 칩으로 그린다(Figma 4.1.2 "현재 단계"). */
  currentStep?: Step;
};

const STEPS = ['따라쓰기', '빈칸', '백지'] as const;
type Step = (typeof STEPS)[number];

/**
 * 학습 단계 탭. Figma "헤더/기본"의 "학습 단계 탭"(I1198:46976;753:1767): 회색 글자만 있다.
 * 필사 화면에서는 지금 단계가 "현재 단계"(보라 연한 바탕, 보라 Caption/14 Medium)다.
 * 단계 사이 이동은 아직 정해지지 않아 누를 수 없는 글자로 둔다.
 * TODO: 단계 이동이 정해지면 고른 회차의 단계로 가는 링크로 바꾼다.
 */
const StepTabs = ({ current }: { current?: Step }) => (
  <ul aria-label="학습 단계" className="flex items-center gap-1.5">
    {STEPS.map((step) => (
      <li
        key={step}
        aria-current={step === current ? 'step' : undefined}
        className={
          step === current
            ? 'rounded-full bg-accent-light py-1.5 pr-3.5 pl-3 text-caption-14 font-medium text-accent'
            : 'rounded-full py-1.5 pr-3.5 pl-3 text-caption-14 font-semibold text-tertiary'
        }
      >
        {step}
      </li>
    ))}
  </ul>
);

/**
 * 로그인한 화면의 헤더. 자료 넣기·회차 구분은 Figma에서 내 자료 탭 아래라 밑줄을 그린다.
 * TODO(#65): 다른 경로를 가리키는 링크에 aria-current가 붙지 않게 한다.
 */
export const AppHeader = ({ showSteps = false, currentStep }: AppHeaderProps) => {
  const navigate = useNavigate();
  const { logout, isPending } = useLogout();

  // 서버 요청이 실패해도 useLogout이 이 기기의 토큰을 지우므로, 결과와 상관없이 로그인 화면으로 간다.
  const handleLogout = () => {
    if (isPending) return;
    logout({ onSettled: () => void navigate({ to: '/login', replace: true }) });
  };

  return (
    <Header
      loggedIn
      onLogoutClick={handleLogout}
      renderLink={renderLink}
      trailing={showSteps || currentStep ? <StepTabs current={currentStep} /> : undefined}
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
};
