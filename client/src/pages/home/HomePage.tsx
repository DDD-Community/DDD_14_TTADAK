import { useNavigate } from '@tanstack/react-router';
import { useState } from 'react';

import { useLogout } from '@/features/auth';
import {
  toMaterialCardView,
  useLastStudiedMaterialId,
  useMaterialList,
  useRemoveMaterial,
  useRenameMaterial,
} from '@/features/material';
import { isApiRequestError } from '@/shared/api/error';
import type { MaterialSort } from '@/shared/api/generated/model';
import iconFolder from '@/shared/assets/icon-folder.svg';
import {
  Button,
  dialog,
  Header,
  Icon,
  InfiniteScrollTrigger,
  LoadingIndicator,
  toast,
} from '@/shared/ui';

import { MaterialCardItem } from '@/pages/home/components/MaterialCardItem';
import { MaterialSortMenu } from '@/pages/home/components/MaterialSortMenu';
import { RenameMaterialDialog } from '@/pages/home/components/RenameMaterialDialog';

export type HomePageProps = {
  sort: MaterialSort;
  onSortChange: (sort: MaterialSort) => void;
};

// TODO(#65): 카드 버튼이 가는 화면(필사·회차 확정·실패)은 각 이슈에서 만든다.
const noop = () => {};

export const HomePage = ({ sort, onSortChange }: HomePageProps) => {
  // 상대 시각의 기준. 렌더마다 바뀌지 않게 처음 그릴 때 한 번 정한다.
  const [now] = useState(() => new Date());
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
  const navigate = useNavigate();
  const { logout, isPending: isLoggingOut } = useLogout();

  // 서버 요청이 실패해도 useLogout이 이 기기의 토큰을 지우므로, 결과와 상관없이 로그인 화면으로 간다.
  const handleLogout = () => {
    if (isLoggingOut) return;
    logout({ onSettled: () => void navigate({ to: '/login', replace: true }) });
  };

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

  const renderContent = () => {
    if (list.isPending) {
      return (
        <div className="flex justify-center py-24">
          <LoadingIndicator label="자료를 불러오는 중…" />
        </div>
      );
    }
    // TODO(#65): 조회 실패·빈 상태 화면은 시안이 나오면 바꾼다. 지금은 문구와 다시 시도만 둔다.
    // 첫 조회 실패만 오류 화면으로 바꾼다. 받은 목록이 있으면 재조회·다음 페이지가 실패해도 목록을 둔다.
    if (!list.data) {
      return (
        <div role="alert" className="flex flex-col items-center gap-4 py-24 text-center">
          <p className="text-title-20 font-bold">자료를 불러오지 못했어요</p>
          <Button variant="secondary" onClick={() => void list.refetch()}>
            다시 시도
          </Button>
        </div>
      );
    }
    if (materials.length === 0) {
      return (
        <p className="py-24 text-center text-title-20 font-bold text-secondary">
          아직 넣은 자료가 없어요
        </p>
      );
    }
    return (
      <>
        <ul className="grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-3">
          {materials.map((material) => {
            const { materialId } = material;
            const title = material.title ?? '';
            return (
              <li key={materialId}>
                <MaterialCardItem
                  title={title}
                  view={toMaterialCardView(material, now)}
                  active={materialId === activeId}
                  onAction={noop}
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
      <Header
        loggedIn
        onLogoutClick={handleLogout}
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
      <main className="mx-auto w-full max-w-312 px-6 pt-20 pb-24">
        <div className="flex items-center justify-between gap-4">
          <h1 className="text-heading-40 font-bold text-primary">내 자료</h1>
          {materials.length > 0 && <MaterialSortMenu value={sort} onChange={onSortChange} />}
        </div>
        <div className="mt-12">{renderContent()}</div>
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
