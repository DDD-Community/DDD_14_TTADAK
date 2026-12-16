const STEPS = ['따라쓰기', '빈칸', '백지'] as const;
export type Step = (typeof STEPS)[number];

/**
 * 학습 단계 탭. Figma "헤더/기본"의 "학습 단계 탭"(I1198:46976;753:1767): 회색 글자만 있다.
 * 필사 화면에서는 지금 단계가 "현재 단계"(보라 연한 바탕, 보라 Caption/14 Medium)다.
 * 단계 사이 이동은 아직 정해지지 않아 누를 수 없는 글자로 둔다.
 * TODO: 단계 이동이 정해지면 고른 회차의 단계로 가는 링크로 바꾼다.
 */
export const StepTabs = ({ current }: { current?: Step }) => (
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
