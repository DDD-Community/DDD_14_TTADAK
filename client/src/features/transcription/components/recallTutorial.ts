import { TRACE_TUTORIAL } from '@/features/transcription/components/traceTutorial';
import type { ScreenTutorial } from '@/features/transcription/hooks/useScreenTutorial';
import type { RecallPreview } from '@/features/transcription/model/recall/preview';

const { preview: tracePreview } = TRACE_TUTORIAL;

/**
 * 백지 필사 처음 안내. 두 쪽이다: 쓰기·힌트·넘기기(Figma 0.2.2.3.1.1) → 힌트 창을 연 채 힌트 내용(0.2.2.3.1.2).
 * 뒤 화면은 따라 쓰기 예시와 같은 글로, 첫 문장을 다 쓰고 둘째 문장을 쓰는 중인 예시 판이다
 */
export const RECALL_TUTORIAL: ScreenTutorial<RecallPreview> = {
  label: '백지 필사 안내',
  actionLabel: '다음 설명 확인하기',
  actionTarget: 'footer',
  steps: [
    {
      target: 'lines',
      title: '원문 없이 떠올려 써요',
      description: '쓰는 동안에는 틀린 곳을 표시하지 않아요. 다 쓴 뒤 원문과 나란히 놓고 비교해요.',
      placement: 'top',
      align: 'end',
    },
    {
      target: 'hint',
      title: '막히면 힌트를 열어요',
      description: '힌트 버튼이나 Tab을 누르면 핵심 키워드와 첫 자음 힌트를 볼 수 있어요.',
      placement: 'bottom',
      align: 'end',
    },
    {
      target: 'complete',
      title: 'Enter로 다음 문장으로 가요',
      // Figma는 "이전·다음 문장 버튼"이지만 백지 화면에는 그 버튼이 없어, 쓴 줄을 눌러 돌아가는 실제 동작으로 적었다
      description:
        '비워 두고 넘어간 문장은 "쓰지 않은 문장"으로 남아요. 쓴 줄을 누르면 그 문장으로 돌아가요.',
      placement: 'top',
      align: 'end',
    },
  ],
  morePages: [
    {
      actionLabel: '백지 필사 시작하기',
      actionTarget: 'footer',
      steps: [
        {
          target: 'hint-keywords',
          title: '핵심 키워드로 떠올려요',
          description: '이 회차에서 꼭 기억할 낱말이에요. 힌트 창은 Tab으로 열고 닫아요.',
          placement: 'left',
          // Figma처럼 카드 아래 끝을 강조 칸 아래 끝에 맞춘다. 힌트 칸이 카드보다 낮아 겹치면 안내가 아래 카드를 내린다
          align: 'end',
        },
        {
          target: 'hint-initials',
          title: '첫 자음으로 문장을 떠올려요',
          description: '지금 쓰는 문장의 첫 자음이에요. 횟수 제한 없이 볼 수 있어요.',
          placement: 'left',
          align: 'end',
        },
        {
          target: 'hint-peek',
          title: '원문을 3초만 볼 수 있어요',
          description:
            '최대 3번까지예요. 보는 동안에는 입력이 멈추고, 지금 문장과 다음 문장이 보여요.',
          placement: 'left',
          align: 'end',
        },
      ],
    },
  ],
  preview: {
    sectionOrder: tracePreview.sectionOrder,
    sectionTitle: tracePreview.sectionTitle,
    keywords: ['뗀석기', '빗살무늬 토기', '고조선'],
    sentences: tracePreview.sentences,
    written: [
      tracePreview.sentences[0].text,
      tracePreview.sentences[1].text.slice(0, tracePreview.cursor.offset),
    ],
    openedIndex: 1,
  },
};
