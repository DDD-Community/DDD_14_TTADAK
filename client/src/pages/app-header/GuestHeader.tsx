import { useNavigate } from '@tanstack/react-router';

import { renderLink } from '@/pages/app-header/renderLink';
import { type Step, StepTabs } from '@/pages/app-header/StepTabs';
import { Header } from '@/shared/ui';

export type GuestHeaderProps = {
  /** 지금 학습 단계. 주면 단계 탭을 보인다(샘플 체험, Figma 0.2.2.1.2) */
  currentStep?: Step;
};

/** 로그인하지 않은 화면(시작 화면·샘플 체험)의 헤더. 로고와 로그인 버튼만 있다(Figma 0.1). */
export const GuestHeader = ({ currentStep }: GuestHeaderProps) => {
  const navigate = useNavigate();
  return (
    <Header
      loggedIn={false}
      onLoginClick={() => void navigate({ to: '/login' })}
      renderLink={renderLink}
      trailing={currentStep ? <StepTabs current={currentStep} /> : undefined}
    />
  );
};
