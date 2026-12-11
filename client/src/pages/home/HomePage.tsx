import { useState } from 'react';

import { pickActiveMaterialId, toMaterialCardView } from '@/features/material';
import type { MaterialSort, MaterialSummary } from '@/shared/api/generated/model';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { Header, Icon } from '@/shared/ui';

import { MaterialCardItem } from '@/pages/home/components/MaterialCardItem';
import { MaterialSortMenu } from '@/pages/home/components/MaterialSortMenu';

// TODO(#65): 5단계에서 목록 API로 바꾼다. 지금은 카드 상태별 모양을 보기 위한 고정 데이터다.
const HOUR = 3_600_000;
const ago = (hours: number) => new Date(Date.now() - hours * HOUR).toISOString();
const MOCK_MATERIALS: MaterialSummary[] = [
  {
    materialId: 1,
    title: '🌻 한국사_핵심정리',
    status: 'CONFIRMED',
    sectionCount: 4,
    charCount: 12400,
    completedSectionCount: 1,
    buttonState: 'CONTINUE',
    lastStudiedAt: ago(2),
    createdAt: ago(24 * 5),
  },
  {
    materialId: 2,
    title: '📘 행정법 총론 3장',
    status: 'CONFIRMED',
    sectionCount: 6,
    charCount: 18200,
    completedSectionCount: 3,
    buttonState: 'CONTINUE',
    lastStudiedAt: ago(26),
    createdAt: ago(24 * 6),
  },
  {
    materialId: 3,
    title: '🧬 생명과학Ⅱ 유전',
    status: 'CONFIRMED',
    sectionCount: 5,
    charCount: 9800,
    completedSectionCount: 0,
    buttonState: 'START',
    lastStudiedAt: null,
    createdAt: ago(24 * 3),
  },
  {
    materialId: 4,
    title: '📗 토익 RC 문법 정리',
    status: 'CONFIRMED',
    sectionCount: 3,
    charCount: 6100,
    completedSectionCount: 3,
    buttonState: 'RESTART',
    lastStudiedAt: ago(24 * 8),
    createdAt: ago(24 * 20),
  },
  {
    materialId: 5,
    title: '회계원리_기말정리',
    status: 'SPLITTING',
    sectionCount: 0,
    charCount: null,
    completedSectionCount: 0,
    buttonState: null,
    lastStudiedAt: null,
    createdAt: ago(0.01),
  },
  {
    materialId: 6,
    title: '경제학원론_스캔본',
    status: 'FAILED',
    sectionCount: 0,
    charCount: null,
    completedSectionCount: 0,
    buttonState: null,
    lastStudiedAt: null,
    createdAt: ago(1),
  },
];

export type HomePageProps = {
  sort: MaterialSort;
  onSortChange: (sort: MaterialSort) => void;
};

const noop = () => {};

export const HomePage = ({ sort, onSortChange }: HomePageProps) => {
  // 상대 시각의 기준. 렌더마다 바뀌지 않게 처음 그릴 때 한 번 정한다.
  const [now] = useState(() => new Date());
  const activeId = pickActiveMaterialId(MOCK_MATERIALS);

  return (
    <>
      <Header
        loggedIn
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
          <MaterialSortMenu value={sort} onChange={onSortChange} />
        </div>
        <ul className="mt-12 grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-3">
          {MOCK_MATERIALS.map((material) => (
            <li key={material.materialId}>
              <MaterialCardItem
                title={material.title ?? ''}
                view={toMaterialCardView(material, now)}
                active={material.materialId === activeId}
                onAction={noop}
                onRename={noop}
                onDelete={noop}
              />
            </li>
          ))}
        </ul>
      </main>
    </>
  );
};
