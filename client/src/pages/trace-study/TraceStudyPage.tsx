import { useNavigate } from '@tanstack/react-router';

import { TraceBoard, useTraceStudyQuery } from '@/features/transcription';
import { AppHeader } from '@/pages/app-header/AppHeader';
import { Button, LoadingIndicator } from '@/shared/ui';

export type TraceStudyPageProps = {
  sectionId: number;
  /** 회차 목록에서 들어오면 있다. 없으면(주소를 직접 열면) "회차 목록으로"가 내 자료로 간다. */
  materialId?: number;
};

/**
 * 따라 쓰기 화면(위키 4.2, Figma 4.1.2). 들어올 때마다 판을 열고 칸 수를 남긴 뒤 치기 시작한다.
 * 헤더는 Figma대로 보인다(위키는 숨김). 본문 폭 1200.
 */
export const TraceStudyPage = ({ sectionId, materialId }: TraceStudyPageProps) => {
  const query = useTraceStudyQuery(sectionId);
  const navigate = useNavigate();
  const goHome = () => void navigate({ to: '/' });
  const goToList = () =>
    materialId === undefined
      ? goHome()
      : void navigate({ to: '/materials/$materialId', params: { materialId } });

  return (
    <div className="min-h-dvh">
      <AppHeader currentStep="따라쓰기" />
      <main className="mx-auto w-full max-w-[1240px] px-5 pt-9 pb-20">
        {query.isPending && (
          <div className="flex justify-center pt-60">
            <LoadingIndicator label="따라 쓰기를 여는 중" />
          </div>
        )}
        {query.isError && (
          <div role="alert" className="flex flex-col items-center gap-6 pt-60 text-center">
            <p className="text-title-20 font-bold text-primary">따라 쓰기를 열지 못했어요</p>
            <div className="flex gap-3">
              <Button variant="secondary" onClick={goHome}>
                내 자료로
              </Button>
              <Button loading={query.isFetching} onClick={() => void query.refetch()}>
                다시 시도
              </Button>
            </div>
          </div>
        )}
        {query.data && (
          <TraceBoard
            key={query.data.studyRecordId}
            study={query.data}
            onExit={goHome}
            onGoToList={goToList}
          />
        )}
      </main>
    </div>
  );
};
