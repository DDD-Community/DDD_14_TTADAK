import { render, screen, within } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { DraftView } from '@/features/section-split/components/DraftView';
import type { DraftSection, GetDraft200 } from '@/shared/api/generated/model';

const section = (order: number, overrides: Partial<DraftSection> = {}): DraftSection => ({
  sectionOrder: order,
  title: `제목 ${order}`,
  keywords: ['가', '나'],
  charCount: 1200,
  estimatedMinutes: 12,
  content: '본문',
  ...overrides,
});

const renderDraft = (draft: GetDraft200) => render(<DraftView draft={draft} actions={null} />);

describe('DraftView', () => {
  it('위쪽에 전체 회차 수, 총 분량, 예상 학습 시간을 보인다', () => {
    renderDraft({
      materialTitle: '한국사',
      sectionCount: 5,
      charCount: 5582,
      estimatedMinutes: 56,
      sections: [1, 2, 3, 4, 5].map((n) => section(n)),
    });

    expect(screen.getByText(/^전체 회차/)).toHaveTextContent('전체 회차 5회차');
    expect(screen.getByText(/^총 분량/)).toHaveTextContent('총 분량 5,582자');
    expect(screen.getByText(/^예상 학습 시간/)).toHaveTextContent('예상 학습 시간 약 56분');
    expect(screen.getByText('한국사')).toBeInTheDocument();
    expect(screen.getAllByRole('listitem', { name: /회차 제목/ })).toHaveLength(5);
  });

  it('회차 카드에 번호·글자 수·제목·키워드·예상 시간을 보인다', () => {
    renderDraft({
      sectionCount: 2,
      sections: [
        section(1, {
          title: '고려시대',
          keywords: ['왕건', '광종', '무신집권기'],
          charCount: 1240,
          estimatedMinutes: 12,
        }),
        section(2),
      ],
    });

    const card = screen.getByRole('listitem', { name: '1회차 고려시대' });
    expect(within(card).getByText('1회차')).toBeInTheDocument();
    expect(within(card).getByText('1,240자')).toBeInTheDocument();
    expect(within(card).getByRole('heading', { name: '고려시대' })).toBeInTheDocument();
    expect(within(card).getByText('#왕건 #광종 #무신집권기')).toBeInTheDocument();
    expect(within(card).getByText('약 12분')).toBeInTheDocument();
  });

  it('AI가 제목·키워드를 만들지 못한 회차도 "n회차" 제목으로 보인다', () => {
    renderDraft({
      sectionCount: 2,
      sections: [section(1), section(2, { title: '', keywords: [] })],
    });

    const card = screen.getByRole('listitem', { name: '2회차 2회차' });
    expect(within(card).getByRole('heading', { name: '2회차' })).toBeInTheDocument();
    expect(within(card).queryByText(/#/)).not.toBeInTheDocument();
  });

  it('회차가 1개면 짧아서 1회차로 만들었다고 알린다', () => {
    renderDraft({ sectionCount: 1, sections: [section(1)] });

    expect(
      screen.getByRole('heading', { level: 1, name: '자료가 짧아 1회차로 만들었어요' }),
    ).toBeInTheDocument();
    expect(screen.getByText('필요하면 직접 나눌 수 있어요.')).toBeInTheDocument();
  });

  it('회차가 여럿이면 확인하고 조정하라고 안내한다', () => {
    renderDraft({ sectionCount: 2, sections: [section(1), section(2)] });

    expect(
      screen.getByRole('heading', { level: 1, name: '회차를 확인하고 조정해 주세요' }),
    ).toBeInTheDocument();
  });
});
