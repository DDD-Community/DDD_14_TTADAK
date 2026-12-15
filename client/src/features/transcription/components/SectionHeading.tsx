import iconX from '@/shared/assets/icon-x.svg';
import { Icon } from '@/shared/ui';

type Props = {
  sectionOrder: number;
  sectionTitle: string;
  onExit: () => void;
};

/**
 * 회차 · 나가기(Figma 4.1.2). 왼쪽에 나가기(✕), 가운데에 회차 배지와 회차 제목.
 * 배지: 보라 연한 바탕, 보라 1px 테두리, Title/20 Bold. 제목: Body/24 Bold.
 */
export const SectionHeading = ({ sectionOrder, sectionTitle, onExit }: Props) => (
  <div className="relative flex h-[42px] items-center justify-center">
    <button
      type="button"
      aria-label="나가기"
      onClick={onExit}
      className="absolute left-0 flex size-[30px] cursor-pointer items-center justify-center rounded-8 text-primary outline-none focus-visible:ring-3 focus-visible:ring-accent"
    >
      <Icon src={iconX} className="size-[30px]" />
    </button>
    <h1 className="flex min-w-0 items-center gap-3.5 px-11">
      <span className="shrink-0 rounded-full border border-accent bg-accent-light px-4 py-1 text-title-20 font-bold text-primary">
        {sectionOrder}회차
      </span>
      {/* 읽을 때 "1회차 제목"으로 띄어 읽게 한다. flex 안이라 화면에는 자리를 차지하지 않는다 */}{' '}
      <span className="truncate text-body-24 font-bold text-primary">{sectionTitle}</span>
    </h1>
  </div>
);
