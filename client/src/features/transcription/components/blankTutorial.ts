import { TRACE_TUTORIAL } from '@/features/transcription/components/traceTutorial';
import type { ScreenTutorial } from '@/features/transcription/hooks/useScreenTutorial';
import type { TranscriptionPreview } from '@/features/transcription/model/trace/preview';

// 원문에서 처음 나오는 낱말 자리를 빈칸으로
const blankOf = (text: string, word: string) => {
  const start = text.indexOf(word);
  // 따라 쓰기 예시 글이 바뀌어 낱말이 없으면 빈칸이 엉뚱한 자리에 생기므로 바로 알린다
  if (start < 0) throw new Error(`빈칸 안내 예시 글에 "${word}"가 없다`);
  return { start, end: start + word.length };
};

const withBlanks = (text: string, words: string[]) => ({
  text,
  blanks: words.map((word) => blankOf(text, word)),
});

const [first, second, third] = TRACE_TUTORIAL.preview.sentences;

/**
 * 빈칸 필사 처음 안내(Figma 4.2.1·0.2.2.2.1). 카드 자리·내용은 따라 쓰기 안내와 같고 첫 카드 제목과 시작 버튼만 다르다.
 * 뒤 화면은 따라 쓰기 예시 판에 빈칸을 뚫어 보인다
 */
export const BLANK_TUTORIAL: ScreenTutorial<TranscriptionPreview> = {
  ...TRACE_TUTORIAL,
  label: '빈칸 필사 안내',
  actionLabel: '빈칸 필사 시작하기',
  steps: TRACE_TUTORIAL.steps.map((step, index) =>
    index === 0 ? { ...step, title: '빈칸을 포함해서 필사해요.' } : step,
  ),
  preview: {
    ...TRACE_TUTORIAL.preview,
    sentences: [
      withBlanks(first.text, ['뗀석기']),
      withBlanks(second.text, ['빗살무늬 토기', '농경']),
      withBlanks(third.text, ['고조선']),
    ],
  },
};
