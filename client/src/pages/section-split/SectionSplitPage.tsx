import { useQueryClient } from '@tanstack/react-query';
import { Link, Navigate, useNavigate, useRouterState } from '@tanstack/react-router';
import { type ReactNode, useEffect, useRef } from 'react';

import {
  confirmErrorMessage,
  DraftReview,
  isProcessing,
  SectionCardSkeleton,
  SKELETON_COUNT,
  SplitHeading,
  SplitFailed,
  splitErrorMessage,
  SplitProgress,
  toConfirmBody,
  useConfirmDraftMutation,
  useDraftQuery,
  useMaterialStatusPolling,
  useSplitAgainMutation,
  useSplitWait,
} from '@/features/section-split';
import { AppHeader } from '@/pages/app-header/AppHeader';
import type { SplitEntry } from '@/pages/section-split/splitEntry';
import type { SplitMethod } from '@/shared/api/generated/model/splitMethod';
import { getGetMaterialStatusQueryKey } from '@/shared/api/generated/material/material';
import { getGetDraftQueryKey } from '@/shared/api/generated/section/section';
import iconCircleAlert from '@/shared/assets/icon-circle-alert.svg';
import { Button, dialog, Icon, toast } from '@/shared/ui';

export type SectionSplitPageProps = {
  materialId: number;
};

/** 3.1·3.2·3.3이 함께 쓰는 본문 틀. Figma 본문 폭 1200, 헤더 아래 72. */
/**
 * 확정한 뒤 가는 곳. 위키는 회차 목록(4.1)인데 아직 화면이 없어 내 자료로 보낸다.
 * TODO(4.1): 회차 목록 화면이 생기면 그 경로로 바꾼다.
 */
const CONFIRMED_DESTINATION = '/';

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
  const { timedOut, restart: restartWait } = useSplitWait(processing);
  const draftQuery = useDraftQuery(materialId, status === 'DRAFT');
  const draft = draftQuery.data;
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const confirm = useConfirmDraftMutation();
  const splitAgain = useSplitAgainMutation();
  const statusKey = getGetMaterialStatusQueryKey(materialId);

  // 202 뒤에는 서버가 나누는 중이다. 바로 나누는 중 화면으로 바꾸고 2초마다 다시 묻는다.
  // 앞 초안은 지워 두어, 다시 나눈 뒤 새 초안을 받기 전에 앞 목록이 잠깐 보이지 않게 한다.
  const showSplitting = () => {
    queryClient.setQueryData(statusKey, (old) =>
      old ? { ...old, status: 'SPLITTING' as const } : old,
    );
    queryClient.removeQueries({ queryKey: getGetDraftQueryKey(materialId) });
    void queryClient.invalidateQueries({ queryKey: statusKey });
  };

  const requestSplit = (splitMethod: SplitMethod) => {
    splitAgain.mutate(
      { materialId, data: { splitMethod } },
      {
        onSuccess: showSplitting,
        onError: (error) => toast({ message: splitErrorMessage(error), warning: true }),
      },
    );
  };

  // 전체 다시 나누기가 끝났을 때 실패면 서버가 앞 초안을 남긴다(LOG-508). 앞 목록을 다시 보여 주며 알린다.
  const regenerating = useRef(false);
  const splitSucceeded = statusQuery.data?.isSplitSucceeded;
  useEffect(() => {
    if (!regenerating.current || status !== 'DRAFT') return;
    regenerating.current = false;
    if (splitSucceeded === false) {
      toast({
        message: '회차를 다시 나누지 못했어요. 앞의 회차 목록을 그대로 두었어요.',
        warning: true,
      });
    }
  }, [status, splitSucceeded]);

  const handleRegenerate = () => {
    void dialog({
      title: '회차를 처음부터 다시 나눌까요?',
      icon: (
        <span className="flex size-14 items-center justify-center rounded-full bg-brand-light">
          <Icon src={iconCircleAlert} className="text-brand" />
        </span>
      ),
      // Figma 3.2.1 두 줄(둘째 줄 끝의 마침표 두 개는 오타로 보고 하나만 쓴다).
      description: (
        <>
          바꾼 순서와 수정한 제목이 모두 사라져요.
          <br />
          고친 글자는 남아요.
        </>
      ),
      cancelLabel: '취소',
      confirmLabel: '전체 다시 나누기',
      onConfirm: async () => {
        try {
          await splitAgain.mutateAsync({ materialId, data: { splitMethod: 'AUTO' } });
        } catch (error) {
          toast({ message: splitErrorMessage(error), warning: true });
          throw error;
        }
        regenerating.current = true;
        showSplitting();
      },
    });
  };

  const handleRetry = () => {
    if (status === 'FAILED') requestSplit('AUTO');
    // 2분을 넘겨 실패를 보였는데 서버가 아직 나누는 중이면 다시 요청하지 않고 기다리기를 처음부터 한다(SEC-27).
    else restartWait();
  };

  const handleConfirm = (items: Parameters<typeof toConfirmBody>[0]) => {
    confirm.mutate(
      { materialId, data: toConfirmBody(items) },
      {
        onSuccess: () => {
          toast({ message: '회차를 확정했어요' });
          void navigate({ to: CONFIRMED_DESTINATION });
        },
        onError: (error) => {
          toast({ message: confirmErrorMessage(error), warning: true });
          // 이미 확정했거나 다시 나누는 중이면(409) 처리 상태를 다시 물어 화면을 맞춘다.
          void queryClient.invalidateQueries({ queryKey: statusKey });
        },
      },
    );
  };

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

  // 나누기 실패(3.3). 2분이 넘으면 서버가 아직 나누는 중이어도 실패 화면을 보여 준다(SEC-07·27).
  if (status === 'FAILED' || timedOut) {
    const pendingMethod = splitAgain.isPending ? splitAgain.variables.data.splitMethod : undefined;
    return (
      <>
        <AppHeader showSteps />
        <Body>
          <SplitFailed
            onRetry={handleRetry}
            onStartWhole={() => requestSplit('NONE')}
            pending={
              pendingMethod === 'NONE' ? 'whole' : pendingMethod === 'AUTO' ? 'retry' : undefined
            }
            backLink={
              <Link
                to="/"
                className="text-caption-14 font-semibold text-tertiary underline underline-offset-2 outline-none focus-visible:rounded-4 focus-visible:ring-3 focus-visible:ring-accent"
              >
                내 자료로 돌아가기
              </Link>
            }
          />
        </Body>
      </>
    );
  }

  // 확정한 자료는 다시 고칠 수 없다(SEC-15). 확정 뒤 가는 곳으로 보낸다.
  if (status === 'CONFIRMED') {
    return <Navigate to={CONFIRMED_DESTINATION} replace />;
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
          <DraftReview
            key={draftQuery.dataUpdatedAt}
            draft={draft}
            source={entry?.source}
            onRegenerate={handleRegenerate}
            onConfirm={handleConfirm}
            confirming={confirm.isPending}
          />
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
