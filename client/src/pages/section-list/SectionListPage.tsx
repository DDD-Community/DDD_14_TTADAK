import { Navigate, useNavigate } from '@tanstack/react-router';
import type { ReactNode } from 'react';

import {
  SectionRow,
  SectionRowSkeleton,
  toSectionRows,
  useSectionsQuery,
} from '@/features/section-list';
import { SplitHeading, SplitSummary } from '@/features/section-split';
import { AppHeader } from '@/pages/app-header/AppHeader';
import { NotFoundPage } from '@/pages/not-found/NotFoundPage';
import { objectParticle } from '@/shared/lib/korean';
import { Button } from '@/shared/ui';

export type SectionListPageProps = {
  materialId: number;
};

const TITLE = '회차를 확인하고 조정해 주세요';
const SKELETON_COUNT = 3;

/** 회차 구분 화면과 같은 본문 틀. Figma 본문 폭 1200, 헤더 아래 72. */
const Body = ({ children }: { children: ReactNode }) => (
  <main className="mx-auto flex w-full max-w-[1240px] flex-col gap-8 px-5 pt-18 pb-20">
    {children}
  </main>
);

/**
 * 확정한 자료의 회차 목록(Figma 4.0, 위키 4.1). 회차마다 단계 칩과 시작하기·이어서 하기·다시하기 버튼을 보여 준다.
 * 내 자료의 카드 버튼과 회차 확정 뒤 이동으로 들어온다. 따라쓰기로 가는 버튼만 따라 쓰기 화면으로 보낸다
 * (빈칸·백지 화면은 아직 없다). 확정 전 자료면 회차 나누기 화면으로 보낸다.
 */
export const SectionListPage = ({ materialId }: SectionListPageProps) => {
  const query = useSectionsQuery(materialId);
  const data = query.data;
  const navigate = useNavigate();

  // 이미 받은 목록이 있으면 다시 묻다가 실패해도 목록을 그대로 둔다. 첫 조회 실패만 오류 화면이다.
  if (!data && query.error?.code === 'DEFAULT_NOT_FOUND') return <NotFoundPage />;
  if (!data && query.error?.code === 'MATERIAL_NOT_CONFIRMED')
    return <Navigate to="/materials/$materialId/split" params={{ materialId }} replace />;

  let content: ReactNode;
  if (!data && query.isError) {
    content = (
      <div role="alert">
        <SplitHeading
          title="회차를 불러오지 못했어요"
          description="잠시 뒤 다시 시도해 주세요."
          actions={
            <Button
              variant="secondary"
              loading={query.isFetching}
              onClick={() => void query.refetch()}
            >
              다시 시도
            </Button>
          }
        />
      </div>
    );
  } else if (!data) {
    content = (
      <>
        <SplitHeading title={TITLE} />
        <p role="status" className="sr-only">
          회차 목록을 불러오는 중이에요
        </p>
        <ul aria-hidden className="flex flex-col gap-2">
          {Array.from({ length: SKELETON_COUNT }, (_, index) => (
            <SectionRowSkeleton key={index} index={index} />
          ))}
        </ul>
      </>
    );
  } else {
    const sections = data.sections ?? [];
    const { rows, firstStart } = toSectionRows(sections);
    const materialTitle = data.materialTitle ?? '';
    content = (
      <>
        <SplitHeading
          title={TITLE}
          // 돌아왔을 때의 설명은 Figma에 아직 없어 그리지 않는다.
          description={
            firstStart
              ? `아직 ${materialTitle}${objectParticle(materialTitle)} 시작하지 않았어요. 1회차부터 시작해볼까요?`
              : undefined
          }
        />
        <SplitSummary
          sectionCount={data.sectionCount ?? sections.length}
          charCount={data.charCount ?? 0}
          estimatedMinutes={data.estimatedMinutes ?? 0}
        />
        <ol aria-label="회차 목록" className="flex flex-col gap-2">
          {sections.map((section, index) => {
            const row = rows[index];
            if (!row) return null;
            const order = section.sectionOrder ?? index + 1;
            const { sectionId } = section;
            const opensTrace = row.action.activity === 'TYPING' && sectionId !== undefined;
            return (
              <li key={section.sectionId ?? order}>
                <SectionRow
                  {...row}
                  order={order}
                  title={section.title || `${order}회차`}
                  keywords={section.keywords ?? []}
                  charCount={section.charCount ?? 0}
                  estimatedMinutes={section.estimatedMinutes ?? 0}
                  onStart={
                    opensTrace
                      ? () =>
                          void navigate({
                            to: '/sections/$sectionId/trace',
                            params: { sectionId },
                            search: { materialId },
                          })
                      : undefined
                  }
                />
              </li>
            );
          })}
        </ol>
      </>
    );
  }

  return (
    <>
      <AppHeader showSteps />
      <Body>{content}</Body>
    </>
  );
};
