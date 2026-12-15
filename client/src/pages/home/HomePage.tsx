import { Link, useNavigate } from '@tanstack/react-router';
import { useState } from 'react';

import {
  toMaterialCardView,
  type MaterialCardState,
  useLastStudiedMaterialId,
  useMaterialList,
  useRemoveMaterial,
  useRenameMaterial,
} from '@/features/material';
import { isApiRequestError } from '@/shared/api/error';
import type { MaterialSort } from '@/shared/api/generated/model';
import iconPlus from '@/shared/assets/icon-plus.svg';
import illustEmptyFile from '@/shared/assets/illust-empty-file.svg';
import { cn } from '@/shared/lib/cn';
import {
  Button,
  buttonClassName,
  dialog,
  FileIconCluster,
  Icon,
  InfiniteScrollTrigger,
  StateView,
  toast,
} from '@/shared/ui';

import { AppHeader } from '@/pages/app-header/AppHeader';
import { MaterialCardItem } from '@/pages/home/components/MaterialCardItem';
import { MaterialListSkeleton } from '@/pages/home/components/MaterialListSkeleton';
import { MaterialSortMenu } from '@/pages/home/components/MaterialSortMenu';
import { RenameMaterialDialog } from '@/pages/home/components/RenameMaterialDialog';

export type HomePageProps = {
  sort: MaterialSort;
  onSortChange: (sort: MaterialSort) => void;
};

// 확정한 자료의 버튼(시작하기·이어서 하기·다시 하기)은 회차 목록으로 간다(LOG-907, 12/11 PM 결정).
// 실패·확정 전 자료의 버튼(자세히 보기·확정하기)은 회차 나누기로 간다(HOM-06). 처리 중 버튼은 눌리지 않는다.
// 다른 상태의 카드 버튼(처리 중 로딩 등)과 같은 Button 모양·상태를 쓰려고 링크가 아니라 버튼에서 이동한다.
const OPENS_SECTION_LIST = new Set<MaterialCardState>(['start', 'continue', 'restart']);
const OPENS_SPLIT = new Set<MaterialCardState>(['failed', 'draft']);

const UploadLink = ({ variant, size }: Parameters<typeof buttonClassName>[0] & object) => (
  <Link to="/upload" className={buttonClassName({ variant, size })}>
    <Icon src={iconPlus} className="size-4" />
    자료 넣기
  </Link>
);

export const HomePage = ({ sort, onSortChange }: HomePageProps) => {
  // 상대 시각의 기준. 렌더마다 바뀌지 않게 처음 그릴 때 한 번 정한다.
  const [now] = useState(() => new Date());
  const navigate = useNavigate();
  const list = useMaterialList(sort);
  const materials = list.data ?? [];
  // 강조할 카드. 고르기 전에는 가장 최근에 학습한 자료다. 고른 자료가 지워지면 다시 그 자료로 돌아간다.
  const lastStudiedId = useLastStudiedMaterialId();
  const [selectedId, setSelectedId] = useState<number>();
  const activeId = materials.some(({ materialId }) => materialId === selectedId)
    ? selectedId
    : lastStudiedId;
  const [renaming, setRenaming] = useState<{ id: number; title: string } | null>(null);
  const rename = useRenameMaterial();
  const remove = useRemoveMaterial();

  const confirmDelete = (materialId: number) =>
    dialog({
      title: '자료를 삭제할까요?',
      description: '이 자료와 필사 기록이 모두 지워져요. 되돌릴 수 없어요.',
      confirmLabel: '삭제',
      destructive: true,
      // 성공하면 목록을 다시 받은 뒤 닫는다. 실패하면 경고 토스트를 띄우고 다시 던져 창을 열어 둔다.
      onConfirm: async () => {
        try {
          await remove.mutateAsync({ materialId });
        } catch (error) {
          toast({
            message: isApiRequestError(error) ? error.message : '자료를 삭제하지 못했어요',
            warning: true,
          });
          throw error;
        }
        toast({ message: '자료를 삭제했어요' });
      },
    });

  // 빈 화면은 가운데의 [자료 넣기] 하나만 둔다.
  const isEmpty = list.data !== undefined && materials.length === 0;

  const renderContent = () => {
    if (list.isPending) return <MaterialListSkeleton />;
    // 첫 조회 실패만 오류 화면으로 바꾼다. 받은 목록이 있으면 재조회·다음 페이지가 실패해도 목록을 둔다.
    if (!list.data) {
      return (
        <StateView
          role="alert"
          icon={
            <div className="text-primary">
              <FileIconCluster />
            </div>
          }
          title="자료를 불러오지 못했어요"
          description="인터넷 연결을 확인하고 다시 시도해 주세요."
          action={
            <Button size="sm" onClick={() => void list.refetch()}>
              다시 시도
            </Button>
          }
        />
      );
    }
    if (isEmpty) {
      return (
        <StateView
          icon={<img src={illustEmptyFile} alt="" width={80} height={80} className="size-20" />}
          title="아직 넣은 자료가 없어요"
          description={
            <span className="text-title-20">자료를 넣으면 회차로 나눠 필사할 수 있어요</span>
          }
          action={<UploadLink size="lg" />}
        />
      );
    }
    return (
      <>
        <ul className="grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-3">
          {materials.map((material) => {
            const { materialId } = material;
            const title = material.title ?? '';
            const view = toMaterialCardView(material, now);
            return (
              <li key={materialId}>
                <MaterialCardItem
                  title={title}
                  view={view}
                  active={materialId === activeId}
                  onAction={() => {
                    if (materialId === undefined) return;
                    if (OPENS_SECTION_LIST.has(view.state))
                      void navigate({ to: '/materials/$materialId', params: { materialId } });
                    else if (OPENS_SPLIT.has(view.state))
                      void navigate({ to: '/materials/$materialId/split', params: { materialId } });
                  }}
                  onSelect={() => setSelectedId(materialId)}
                  onRename={() => {
                    if (materialId !== undefined) setRenaming({ id: materialId, title });
                  }}
                  onDelete={() => {
                    if (materialId !== undefined) void confirmDelete(materialId);
                  }}
                />
              </li>
            );
          })}
        </ul>
        <InfiniteScrollTrigger
          // 정렬을 바꾸는 동안 보이는 이전 목록에서는 다음 페이지를 받지 않는다.
          hasNextPage={list.hasNextPage && !list.isPlaceholderData}
          isFetchingNextPage={list.isFetchingNextPage}
          fetchNextPage={list.fetchNextPage}
          isFetchNextPageError={list.isFetchNextPageError}
        />
      </>
    );
  };

  return (
    <>
      <AppHeader />
      {/* 헤더(80px)를 뺀 높이를 채워, 빈 화면·오류 안내가 남은 자리의 가운데에 오게 한다. */}
      <main className="mx-auto flex min-h-[calc(100svh-5rem)] w-full max-w-312 flex-col px-6 pt-20 pb-24">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-heading-40 font-bold text-primary">내 자료</h1>
          {!isEmpty && (
            <div className="flex items-center gap-8">
              <MaterialSortMenu value={sort} onChange={onSortChange} />
              <UploadLink variant="outline" />
            </div>
          )}
        </div>
        {/* 카드 목록만 제목과 띄운다. 안내는 제목 아래 남은 자리 전체의 가운데에 둔다. */}
        <div
          className={cn(
            'flex flex-1 flex-col',
            (list.isPending || materials.length > 0) && 'mt-12',
          )}
        >
          {renderContent()}
        </div>
      </main>
      {renaming && (
        <RenameMaterialDialog
          key={renaming.id}
          open
          onOpenChange={(open) => {
            if (!open) setRenaming(null);
          }}
          currentTitle={renaming.title}
          onSubmit={(title) => rename.mutateAsync({ materialId: renaming.id, data: { title } })}
        />
      )}
    </>
  );
};
