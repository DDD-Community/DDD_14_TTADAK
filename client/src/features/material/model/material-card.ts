import type { MaterialSummary } from '@/shared/api/generated/model';
import { formatAddedAt, formatRelativeTime } from '@/shared/lib/relative-time';

export type MaterialCardState =
  'start' | 'continue' | 'restart' | 'processing' | 'failed' | 'draft';

/** 자료 카드에 보일 글과 값. 화면 요소(아이콘·버튼 모양)는 화면이 state로 정한다. */
export type MaterialCardView = {
  state: MaterialCardState;
  meta: string | null;
  progress: { value: number; max: number } | null;
  progressStartLabel: string | null;
  progressEndLabel: string | null;
  actionLabel: string;
  actionDisabled: boolean;
  showMenu: boolean;
};

const EMPTY = {
  meta: null,
  progress: null,
  progressStartLabel: null,
  progressEndLabel: null,
  actionDisabled: false,
  showMenu: true,
} as const;

// 글자 수가 0이거나 없으면 "0자"를 쓰지 않는다.
const formatMeta = (sectionCount: number, charCount: number | undefined) =>
  !charCount
    ? `${sectionCount}회차`
    : `${sectionCount}회차 · ${charCount.toLocaleString('ko-KR')}자`;

const confirmedView = (material: MaterialSummary, now: Date): MaterialCardView => {
  const total = material.sectionCount ?? 0;
  const completed = material.completedSectionCount ?? 0;
  const studiedAt = material.lastStudiedAt
    ? formatRelativeTime(material.lastStudiedAt, now)
    : material.createdAt && formatAddedAt(material.createdAt, now);
  const base = {
    ...EMPTY,
    meta: formatMeta(total, material.charCount),
    progress: { value: completed, max: total },
  };

  switch (material.buttonState) {
    case 'RESTART':
      return {
        ...base,
        state: 'restart',
        progressStartLabel: `${total}회차 모두 완료`,
        progressEndLabel: studiedAt || null,
        actionLabel: '다시 하기',
      };
    case 'CONTINUE':
      return {
        ...base,
        state: 'continue',
        progressStartLabel: `${total}회차 중 ${completed}회차 완료`,
        progressEndLabel: studiedAt || null,
        actionLabel: '이어서 하기',
      };
    default:
      return {
        ...base,
        state: 'start',
        progressStartLabel: '아직 시작 전',
        progressEndLabel: material.createdAt ? formatAddedAt(material.createdAt, now) : null,
        actionLabel: '시작하기',
      };
  }
};

/** 목록 API의 자료 하나를 카드에 보일 내용으로 바꾼다. 문구는 정책 문서(HOM-01~06)를 따른다. */
export const toMaterialCardView = (
  material: MaterialSummary,
  now: Date = new Date(),
): MaterialCardView => {
  switch (material.status) {
    case 'CONFIRMED':
      return confirmedView(material, now);
    case 'FAILED':
      return { ...EMPTY, state: 'failed', meta: '나누지 못했어요', actionLabel: '자세히 보기' };
    // 버튼 이름은 API 계약(buttonState CONFIRM)을 따른다. 카드 모양은 시안에 없다.
    case 'DRAFT':
      return { ...EMPTY, state: 'draft', actionLabel: '확정하기' };
    default:
      return {
        ...EMPTY,
        state: 'processing',
        meta: '회차 나누는 중',
        progressStartLabel: '1분쯤 걸려요. 다른 화면으로 가도 돼요',
        actionLabel: '나누는 중',
        actionDisabled: true,
        showMenu: false,
      };
  }
};

/** 강조할 카드: 최근 학습 시각이 가장 늦은 자료. 학습 기록이 없으면 null. */
export const pickActiveMaterialId = (materials: MaterialSummary[]): number | null => {
  let active: { id: number; time: number } | null = null;
  for (const { materialId, lastStudiedAt } of materials) {
    if (materialId === undefined || !lastStudiedAt) continue;
    const time = new Date(lastStudiedAt).getTime();
    if (Number.isNaN(time)) continue;
    if (!active || time > active.time) active = { id: materialId, time };
  }
  return active?.id ?? null;
};
