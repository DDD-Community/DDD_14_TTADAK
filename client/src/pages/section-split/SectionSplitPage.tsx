import { useRouterState } from '@tanstack/react-router';
import type { ReactNode } from 'react';

import {
  DraftReview,
  isProcessing,
  SectionCardSkeleton,
  SKELETON_COUNT,
  SplitHeading,
  SplitProgress,
  useDraftQuery,
  useMaterialStatusPolling,
  useSplitWait,
} from '@/features/section-split';
import { AppHeader } from '@/pages/app-header/AppHeader';
import type { SplitEntry } from '@/pages/section-split/splitEntry';
import { Button } from '@/shared/ui';

export type SectionSplitPageProps = {
  materialId: number;
};

/** 3.1·3.2·3.3이 함께 쓰는 본문 틀. Figma 본문 폭 1200, 헤더 아래 72. */
const Body = ({ children }: { children: ReactNode }) => (
  <main className="mx-auto flex w-full max-w-[1240px] flex-col gap-8 px-5 pt-18 pb-20">
    {children}
  </main>
);

/**
 * 회차 구분 화면(위키 3.1–3.3). 처리 상태를 2초마다 물어 나누는 중(3.1)을 보여 주고,
 * 초안이 나오면 회차 확인(3.2), 실패하거나 2분이 넘으면 나누기 실패(3.3)로 바꾼다.
 * 서버는 화면을 떠나도 계속 나누므로, 내 자료의 처리 중 카드에서 다시 들어오면 이어서 묻는다.
 */
export const SectionSplitPage = ({ materialId }: SectionSplitPageProps) => {
  const entry: SplitEntry | undefined = useRouterState({
    select: (state) => state.location.state.splitEntry,
  });
  const statusQuery = useMaterialStatusPolling(materialId);
  const status = statusQuery.data?.status;
  const processing = isProcessing(status) && !statusQuery.isError;
  const { timedOut } = useSplitWait(processing);
  const draftQuery = useDraftQuery(materialId, status === 'DRAFT');
  const draft = draftQuery.data;

  // 이미 회차 확인을 보고 있으면 뒤에서 다시 묻다 한 번 실패해도 고치던 목록을 지우지 않는다.
  if (statusQuery.isError && !(status === 'DRAFT' && draft)) {
    return (
      <>
        <AppHeader showSteps />
        <Body>
          <SplitHeading
            title="처리 상태를 불러오지 못했어요"
            description="잠시 뒤 다시 시도해 주세요."
            actions={
              <Button variant="secondary" onClick={() => void statusQuery.refetch()}>
                다시 시도
              </Button>
            }
          />
        </Body>
      </>
    );
  }

  // TODO(#108): 회차 나누기 실패(3.3). 2분이 넘으면 서버가 아직 나누는 중이어도 실패 화면을 보여 준다(SEC-07·27).
  if (status === 'FAILED' || timedOut) {
    return (
      <>
        <AppHeader showSteps />
        <Body>
          <SplitHeading
            title="회차를 나누지 못했어요"
            description="원문은 그대로 있어요."
            source={entry?.source}
          />
        </Body>
      </>
    );
  }

  // TODO(#107): 확정(CONFIRMED)한 자료는 회차 목록으로 보낸다.
  if (status === 'CONFIRMED') {
    return (
      <>
        <AppHeader showSteps />
        <Body>
          <SplitHeading title="이미 회차를 확정했어요" description="" source={entry?.source} />
        </Body>
      </>
    );
  }

  if (status === 'DRAFT' && draftQuery.isError) {
    return (
      <>
        <AppHeader showSteps />
        <Body>
          <SplitHeading
            title="회차를 불러오지 못했어요"
            description="잠시 뒤 다시 시도해 주세요."
            source={entry?.source}
            actions={
              <Button variant="secondary" onClick={() => void draftQuery.refetch()}>
                다시 시도
              </Button>
            }
          />
        </Body>
      </>
    );
  }

  if (status === 'DRAFT' && draft) {
    return (
      <>
        <AppHeader showSteps />
        <Body>
          <DraftReview key={draftQuery.dataUpdatedAt} draft={draft} source={entry?.source} />
        </Body>
      </>
    );
  }

  const label = status === 'EXTRACTING' ? '문서 읽는 중...' : '회차 나누는 중...';

  return (
    <>
      <AppHeader showSteps />
      <Body>
        <SplitHeading
          title="자료를 회차로 나누는 중이에요"
          description="타닥이 자료를 읽고 시대 흐름에 맞춰 회차를 나누고 있어요."
          source={entry?.source}
          actions={
            // 나누는 동안에는 누를 수 없다(Figma 3.1: 회색 글자와 스피너).
            <>
              <Button variant="secondary" disabled loading>
                전체 다시 나누기
              </Button>
              <Button variant="secondary" disabled loading>
                이대로 시작하기
              </Button>
            </>
          }
        />
        <SplitProgress label={label} />
        <ul aria-label="나눌 회차 자리" className="flex flex-col gap-5">
          {Array.from({ length: SKELETON_COUNT }, (_, index) => (
            <SectionCardSkeleton key={index} index={index} first={index === 0} />
          ))}
        </ul>
      </Body>
    </>
  );
};
