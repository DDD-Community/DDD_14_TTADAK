import { Link, Navigate, notFound, useNavigate, useParams } from '@tanstack/react-router';
import { useEffect } from 'react';

import {
  DraftView,
  ExtractFailedView,
  SplitFailedView,
  SplittingView,
  toConfirmSections,
  useConfirmDraft,
  useDraft,
  useSplitProgress,
} from '@/features/section-split';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { isApiRequestError } from '@/shared/api/error';
import type { SplitMethod } from '@/shared/api/generated/model';
import { useCreateSplit } from '@/shared/api/generated/section/section';
import { Button, Header, type HeaderLinkProps, Icon, LoadingIndicator, toast } from '@/shared/ui';

const renderLink = ({ href, children, ...props }: HeaderLinkProps) => (
  <Link to={href} {...props}>
    {children}
  </Link>
);

/**
 * 회차 나누기 화면(위키 3.1·3.2·3.3). 처리 상태로 보여 줄 화면을 정해,
 * 업로드 뒤에도 내 자료의 처리 중·실패 카드에서도 같은 경로로 들어온다.
 * TODO(#64): 비로그인이면 로그인 화면으로 보내고, 로그아웃 버튼을 연결한다.
 */
export const SectionSplitPage = () => {
  const { materialId } = useParams({ from: '/materials/$materialId/split' });
  const progress = useSplitProgress(materialId);
  const draft = useDraft(materialId, progress.phase === 'draft');
  // 초안을 부르는 사이에 상태가 바뀌면(409) 상태를 다시 물어 맞는 화면으로 간다.
  const draftNotReady =
    isApiRequestError(draft.error) && draft.error.code === 'MATERIAL_DRAFT_NOT_READY';
  const { restart } = progress;
  useEffect(() => {
    if (draftNotReady) restart();
  }, [draftNotReady, restart]);

  const navigate = useNavigate();
  const confirm = useConfirmDraft(materialId);
  const handleConfirm = () => {
    if (!draft.data || draft.isFetching || confirm.isPending) return;
    confirm.mutate(
      { materialId, data: { sections: toConfirmSections(draft.data) } },
      {
        // TODO(4.1 회차 목록): 경로가 생기면 회차 목록으로 보낸다.
        onSuccess: () => navigate({ to: '/', replace: true }),
        onError: (confirmError) => {
          // 이미 확정했거나 나누는 중이면 상태를 다시 물어 맞는 화면으로 간다.
          if (isApiRequestError(confirmError) && confirmError.code === 'MATERIAL_NOT_DRAFT') {
            restart();
            return;
          }
          // 문장을 만들지 못한 500의 문구(openapi). 그 밖의 거절 문구는 SEC-25에서 정한다.
          toast({
            warning: true,
            message:
              isApiRequestError(confirmError) && confirmError.status === 500
                ? '필사를 준비하지 못했어요. 잠시 뒤 다시 확정해 주세요.'
                : '회차를 확정하지 못했어요. 잠시 뒤 다시 시도해 주세요.',
          });
        },
      },
    );
  };

  const split = useCreateSplit();
  const handleSplit = (method: SplitMethod) => {
    if (split.isPending) return;
    split.mutate(
      { materialId, data: { splitMethod: method } },
      {
        // 서버가 나누기를 시작했으니 3.1로 돌아가 다시 묻는다. 2분 시간도 처음부터 잰다.
        onSuccess: () => restart(),
        onError: (splitError) => {
          // 아직 나누는 중이거나(2분이 넘은 뒤) 상태가 바뀌었으면(409) 상태를 다시 물어 맞는 화면으로 간다.
          if (isApiRequestError(splitError) && splitError.code === 'MATERIAL_NOT_SPLITTABLE') {
            restart();
            return;
          }
          toast({ warning: true, message: '다시 나누지 못했어요. 잠시 뒤 다시 시도해 주세요.' });
        },
      },
    );
  };

  const error = progress.error ?? (draftNotReady ? null : draft.error);
  if (error) {
    if (isApiRequestError(error) && error.status === 404) throw notFound();
    throw error;
  }

  // TODO(4.1 회차 목록): 경로가 생기면 확정한 자료는 회차 목록으로 보낸다.
  if (progress.phase === 'confirmed') return <Navigate to="/" replace />;

  return (
    <>
      <Header
        loggedIn
        renderLink={renderLink}
        // Figma에서 회차 나누기는 내 자료 탭 아래라 밑줄을 그린다. TODO(#65): 내 자료 경로로 바꾼다.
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
      {/* Figma 본문 폭 1200, 헤더 아래 약 72. 좁은 화면에서도 좌우 20을 둔다. */}
      <main className="mx-auto flex w-full max-w-[1240px] flex-col gap-8 px-5 pt-18 pb-20">
        {(progress.phase === undefined || progress.phase === 'in-progress') && (
          <SplittingView status={progress.status} slow={progress.slow} />
        )}
        {progress.phase === 'draft' &&
          (draft.data ? (
            <DraftView
              draft={draft.data}
              actions={
                <>
                  {/* TODO(#109): 전체 다시 나누기 */}
                  <Button variant="secondary" disabled>
                    전체 다시 나누기
                  </Button>
                  <Button
                    disabled={draft.isFetching}
                    loading={confirm.isPending}
                    onClick={handleConfirm}
                  >
                    이대로 시작하기
                  </Button>
                </>
              }
            />
          ) : (
            <LoadingIndicator label="회차를 불러오는 중" className="mx-auto mt-20" />
          ))}
        {progress.phase === 'split-failed' && (
          <SplitFailedView
            onSplit={handleSplit}
            pendingMethod={split.isPending ? split.variables.data.splitMethod : null}
            backLink={
              // TODO(#65): 내 자료 경로로 바꾼다.
              <Link
                to="/"
                className="rounded-4 text-caption-14 font-semibold text-tertiary underline outline-none focus-visible:ring-3 focus-visible:ring-accent"
              >
                내 자료로 돌아가기
              </Link>
            }
          />
        )}
        {progress.phase === 'extract-failed' && (
          <ExtractFailedView
            reason={progress.failureReason}
            backLink={
              // TODO(#65): 내 자료 경로로 바꾼다.
              <Link
                to="/"
                className="flex h-11 items-center rounded-16 bg-brand px-6 text-caption-16 font-semibold text-white outline-none hover:bg-orange-700 focus-visible:ring-3 focus-visible:ring-accent"
              >
                내 자료로 돌아가기
              </Link>
            }
          />
        )}
      </main>
    </>
  );
};
