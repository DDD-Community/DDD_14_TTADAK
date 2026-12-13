import { describe, expect, it } from 'vitest';

import type { MaterialSummary } from '@/shared/api/generated/model';

import {
  pickLastStudiedMaterialId,
  toMaterialCardView,
} from '@/features/material/model/material-card';

const NOW = new Date(2026, 11, 11, 15, 0);

const confirmed = (overrides: Partial<MaterialSummary>): MaterialSummary => ({
  materialId: 1,
  title: '한국사_핵심정리',
  status: 'CONFIRMED',
  sectionCount: 4,
  charCount: 12400,
  completedSectionCount: 0,
  buttonState: 'START',
  lastStudiedAt: null,
  createdAt: new Date(2026, 11, 8, 15, 0).toISOString(),
  ...overrides,
});

describe('toMaterialCardView', () => {
  it('시작 전: 회차·글자 수, 빈 진행 막대, 넣은 시각, 시작하기', () => {
    expect(toMaterialCardView(confirmed({}), NOW)).toEqual({
      state: 'start',
      meta: '4회차 · 12,400자',
      progress: { value: 0, max: 4 },
      progressStartLabel: '아직 시작 전',
      progressEndLabel: '3일 전에 넣음',
      actionLabel: '시작하기',
      actionDisabled: false,
      showMenu: true,
    });
  });

  it('진행 중: 완료 회차, 최근 학습 시각, 이어서 하기', () => {
    const view = toMaterialCardView(
      confirmed({
        buttonState: 'CONTINUE',
        completedSectionCount: 1,
        lastStudiedAt: new Date(2026, 11, 11, 13, 0).toISOString(),
      }),
      NOW,
    );

    expect(view).toMatchObject({
      state: 'continue',
      progress: { value: 1, max: 4 },
      progressStartLabel: '4회차 중 1회차 완료',
      progressEndLabel: '2시간 전',
      actionLabel: '이어서 하기',
    });
  });

  it('모두 완료: 가득 찬 막대, 다시 하기', () => {
    const view = toMaterialCardView(
      confirmed({
        buttonState: 'RESTART',
        sectionCount: 3,
        completedSectionCount: 3,
        lastStudiedAt: new Date(2026, 11, 10, 9, 0).toISOString(),
      }),
      NOW,
    );

    expect(view).toMatchObject({
      state: 'restart',
      progress: { value: 3, max: 3 },
      progressStartLabel: '3회차 모두 완료',
      progressEndLabel: '어제',
      actionLabel: '다시 하기',
    });
  });

  it('글자 수가 0이면 회차 수만 쓴다', () => {
    expect(toMaterialCardView(confirmed({ charCount: 0 }), NOW).meta).toBe('4회차');
  });

  it.each(['EXTRACTING', 'SPLITTING', 'REFINING'] as const)(
    '처리 중(%s): 버튼을 막고 메뉴를 숨긴다',
    (status) => {
      expect(
        toMaterialCardView(
          confirmed({ status, buttonState: 'PROCESSING', sectionCount: 0, charCount: 0 }),
          NOW,
        ),
      ).toEqual({
        state: 'processing',
        meta: '회차 나누는 중',
        progress: null,
        progressStartLabel: '1분쯤 걸려요. 다른 화면으로 가도 돼요',
        progressEndLabel: null,
        actionLabel: '나누는 중',
        actionDisabled: true,
        showMenu: false,
      });
    },
  );

  it('실패: 안내 문구와 자세히 보기', () => {
    expect(
      toMaterialCardView(confirmed({ status: 'FAILED', buttonState: 'VIEW_DETAIL' }), NOW),
    ).toEqual({
      state: 'failed',
      meta: '나누지 못했어요',
      progress: null,
      progressStartLabel: null,
      progressEndLabel: null,
      actionLabel: '자세히 보기',
      actionDisabled: false,
      showMenu: true,
    });
  });

  it('확정 전(DRAFT): 확정하기', () => {
    expect(
      toMaterialCardView(confirmed({ status: 'DRAFT', buttonState: 'CONFIRM' }), NOW),
    ).toMatchObject({ state: 'draft', actionLabel: '확정하기', showMenu: true });
  });
});

describe('pickLastStudiedMaterialId', () => {
  it('최근 학습 시각이 가장 늦은 자료를 고른다', () => {
    const materials = [
      confirmed({ materialId: 1, lastStudiedAt: '2026-12-10T09:00:00+09:00' }),
      confirmed({ materialId: 2, lastStudiedAt: '2026-12-11T13:00:00+09:00' }),
      confirmed({ materialId: 3, lastStudiedAt: null }),
    ];

    expect(pickLastStudiedMaterialId(materials)).toBe(2);
  });

  it('학습 기록이 없으면 null', () => {
    expect(pickLastStudiedMaterialId([confirmed({ materialId: 1 })])).toBeNull();
  });

  it('날짜로 읽을 수 없는 학습 시각은 건너뛴다', () => {
    const materials = [
      confirmed({ materialId: 1, lastStudiedAt: 'not-a-date' }),
      confirmed({ materialId: 2, lastStudiedAt: '2026-12-10T09:00:00+09:00' }),
    ];

    expect(pickLastStudiedMaterialId(materials)).toBe(2);
  });
});
