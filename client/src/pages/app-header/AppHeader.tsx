import { useNavigate } from '@tanstack/react-router';

import { useLogout } from '@/features/auth';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { renderLink } from '@/pages/app-header/renderLink';
import { type Step, StepTabs } from '@/pages/app-header/StepTabs';
import { Header, Icon } from '@/shared/ui';

export type AppHeaderProps = {
  /** 따라쓰기·빈칸·백지 학습 단계 탭을 보인다. 회차 구분(Figma 3.x 헤더)에서 쓴다. */
  showSteps?: boolean;
  /** 지금 학습 단계. 주면 단계 탭을 보이고 그 단계를 보라 칩으로 그린다(Figma 4.1.2 "현재 단계"). */
  currentStep?: Step;
};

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
      homeHref="/home"
      onLogoutClick={handleLogout}
      renderLink={renderLink}
      trailing={showSteps || currentStep ? <StepTabs current={currentStep} /> : undefined}
      tabs={[
        {
          key: 'materials',
          label: '내 자료',
          href: '/home',
          icon: <Icon src={iconFolder} className="size-6.25" />,
          active: true,
        },
      ]}
    />
  );
};
