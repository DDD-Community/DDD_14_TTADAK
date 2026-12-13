import { describe, expect, it } from 'vitest';

import {
  displayTitle,
  editParagraph,
  fromDraft,
  makeItem,
  moveItem,
  clampTitle,
  isTitleValid,
  removeItem,
  renameItem,
  mergeWithNext,
  splitItem,
  toParagraphs,
  summarize,
  toConfirmBody,
} from '@/features/section-split/model/draftSections';

describe('fromDraft', () => {
  it('sectionOrder 순서로 두고 회차마다 다른 key를 붙인다', () => {
    const items = fromDraft({
      sections: [
        { sectionOrder: 2, title: '고려', keywords: ['왕건'], content: '나', charCount: 1240 },
        { sectionOrder: 1, title: '고조선', keywords: ['8조법'], content: '가', charCount: 912 },
      ],
    });

    expect(items.map((item) => item.title)).toEqual(['고조선', '고려']);
    expect(items[0]?.charCount).toBe(912);
    expect(new Set(items.map((item) => item.key)).size).toBe(2);
  });

  it('서버 값이 없으면 글로 글자 수와 예상 시간을 계산한다', () => {
    const [item] = fromDraft({ sections: [{ sectionOrder: 1, content: '가'.repeat(1243) }] });

    expect(item).toMatchObject({ title: '', keywords: [], charCount: 1243, estimatedMinutes: 12 });
  });
});

describe('displayTitle', () => {
  it('AI 제목이 비면 n회차로 보여 준다', () => {
    expect(displayTitle({ title: '' }, 2)).toBe('3회차');
    expect(displayTitle({ title: '  ' }, 0)).toBe('1회차');
    expect(displayTitle({ title: '고려' }, 0)).toBe('고려');
  });
});

describe('summarize', () => {
  it('회차 수, 글자 수의 합, 합으로 계산한 예상 시간을 낸다', () => {
    const items = [
      makeItem({ title: 'a', keywords: [], content: '가'.repeat(649) }),
      makeItem({ title: 'b', keywords: [], content: '가'.repeat(649) }),
    ];

    // 회차마다 6분씩이지만 합 1,298자로 계산하면 13분이다.
    expect(summarize(items)).toEqual({ sectionCount: 2, charCount: 1298, estimatedMinutes: 13 });
  });
});

describe('toConfirmBody', () => {
  it('화면 순서대로 보내고 빈 제목은 "n회차"로 채운다', () => {
    const items = [
      makeItem({ title: '고려', keywords: ['왕건'], content: '가나' }),
      makeItem({ title: ' ', keywords: ['세종'], content: '다라' }),
    ];
    expect(toConfirmBody(items)).toEqual({
      sections: [
        { title: '고려', keywords: ['왕건'], content: '가나' },
        { title: '2회차', keywords: ['세종'], content: '다라' },
      ],
    });
  });
});

describe('제목', () => {
  it('30자까지 받고 31자째부터 자른다', () => {
    expect(clampTitle('가'.repeat(30))).toHaveLength(30);
    expect(clampTitle('가'.repeat(31))).toHaveLength(30);
    // 두 단위 글자는 반으로 자르지 않는다.
    expect(clampTitle(`${'가'.repeat(29)}😀`)).toBe('가'.repeat(29));
  });

  it('줄바꿈은 뺀다', () => {
    expect(clampTitle('고려\n시대')).toBe('고려시대');
  });

  it('비었거나 빈칸뿐이면 고칠 수 없고 1자부터 고칠 수 있다', () => {
    expect(isTitleValid('')).toBe(false);
    expect(isTitleValid('   ')).toBe(false);
    expect(isTitleValid('가')).toBe(true);
  });

  it('고른 회차의 제목만 바꾸고 앞뒤 빈칸을 뺀다', () => {
    const items = [
      makeItem({ title: '고려', keywords: ['왕건'], content: '가' }),
      makeItem({ title: '조선', keywords: ['세종'], content: '나' }),
    ];
    const renamed = renameItem(items, items[1].key, '  조선 후기 ');
    expect(renamed.map((item) => item.title)).toEqual(['고려', '조선 후기']);
  });
});

describe('removeItem', () => {
  it('고른 회차만 빼고 순서를 지킨다', () => {
    const items = ['가', '나', '다'].map((title) =>
      makeItem({ title, keywords: [title], content: title }),
    );
    expect(removeItem(items, items[1].key).map((item) => item.title)).toEqual(['가', '다']);
  });
});

describe('toParagraphs', () => {
  it('줄바꿈으로 끊고 빈 줄은 문단으로 치지 않는다', () => {
    const content = '첫 문단\n\n둘째 문단\n   \n셋째';
    expect(toParagraphs(content)).toEqual([
      { text: '첫 문단', start: 0, end: 4 },
      { text: '둘째 문단', start: 6, end: 11 },
      { text: '셋째', start: 16, end: 18 },
    ]);
  });
});

describe('splitItem', () => {
  const source = makeItem({ title: '고려', keywords: ['왕건'], content: '가나\n\n다라\n마' });
  const other = makeItem({ title: '조선', keywords: ['세종'], content: '바' });

  it('고른 문단 앞에서 둘로 나누고 새 회차는 제목을 비우고 키워드를 물려받는다', () => {
    const [front, back, rest] = splitItem([source, other], source.key, 1);

    expect(front).toMatchObject({ key: source.key, title: '고려', content: '가나', charCount: 2 });
    expect(back).toMatchObject({
      title: '',
      keywords: ['왕건'],
      content: '다라\n마',
      charCount: 3,
    });
    expect(back?.key).not.toBe(source.key);
    expect(rest).toBe(other);
  });

  it('첫 문단 앞이나 마지막 문단 뒤에서는 나누지 않는다', () => {
    expect(splitItem([source], source.key, 0)).toEqual([source]);
    expect(splitItem([source], source.key, 3)).toEqual([source]);
  });
});

describe('moveItem', () => {
  const item = (title: string) => makeItem({ title, keywords: ['키'], content: title });
  const [a, b, c] = [item('가'), item('나'), item('다')];

  it('앞으로도 뒤로도 옮긴다', () => {
    expect(moveItem([a, b, c], 0, 2)).toEqual([b, c, a]);
    expect(moveItem([a, b, c], 2, 0)).toEqual([c, a, b]);
  });

  it('범위 밖이거나 같은 자리면 그대로 둔다', () => {
    const items = [a, b, c];
    expect(moveItem(items, 1, 1)).toBe(items);
    expect(moveItem(items, 0, 3)).toBe(items);
    expect(moveItem(items, 0, -1)).toBe(items);
  });
});

describe('mergeWithNext', () => {
  const source = makeItem({ title: '고려', keywords: ['왕건'], content: '가나\n\n다라\n마' });
  const other = makeItem({ title: '조선', keywords: ['세종'], content: '바' });

  it('나눈 두 회차를 다시 합치고, 나눈 뒤 고친 글자는 남긴다', () => {
    const split = splitItem([source, other], source.key, 1);
    const backKey = split[1]?.key ?? '';
    const edited = editParagraph(split, backKey, 0, '다라바');

    const merged = mergeWithNext(edited, source.key, backKey, '\n\n');

    expect(merged).toHaveLength(2);
    expect(merged[0]).toMatchObject({
      key: source.key,
      title: '고려',
      content: '가나\n\n다라바\n마',
      charCount: 6,
    });
    expect(merged[1]).toBe(other);
  });

  it('두 회차가 붙어 있지 않으면 그대로 둔다', () => {
    const items = [source, other];
    expect(mergeWithNext(items, source.key, 'none', '\n')).toBe(items);
    expect(mergeWithNext(items, other.key, source.key, '\n')).toBe(items);
  });
});

describe('editParagraph', () => {
  const source = makeItem({ title: '고려', keywords: ['왕건'], content: '가나\n\n다라\n마' });

  it('고른 문단만 바꾸고 글자 수를 다시 센다', () => {
    const [edited] = editParagraph([source], source.key, 1, '다라바사');

    expect(edited).toMatchObject({
      key: source.key,
      content: '가나\n\n다라바사\n마',
      charCount: 7,
    });
  });

  it('줄바꿈은 빈칸으로 바꾸고, 비우거나 같으면 그대로 둔다', () => {
    expect(editParagraph([source], source.key, 0, '가\n나')[0]?.content).toBe('가 나\n\n다라\n마');
    const items = [source];
    expect(editParagraph(items, source.key, 0, '  ')).toBe(items);
    expect(editParagraph(items, source.key, 0, '가나')[0]).toBe(source);
  });
});
