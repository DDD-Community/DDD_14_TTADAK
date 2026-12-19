import type { ScreenTutorial } from '@/features/transcription/hooks/useScreenTutorial';
import type { TranscriptionPreview } from '@/features/transcription/model/trace/preview';

const TYPED = '신석기 시대에는 빗살무늬 토기를';

/** 따라 쓰기 처음 안내(Figma 4.1.1). 뒤 화면은 실제 자료 대신 이 예시 판을 보인다 */
export const TRACE_TUTORIAL: ScreenTutorial<TranscriptionPreview> = {
  label: '따라 쓰기 안내',
  actionLabel: '따라쓰기 시작하기',
  actionTarget: 'footer',
  steps: [
    {
      target: 'lines',
      title: '회색 글자 위에 그대로 따라 쳐요',
      description: '맞게 친 글자는 진하게 바뀌어요. 문장을 넘길 때는 Enter나 Space를 치면 넘어가요',
      placement: 'right',
    },
    {
      target: 'progress',
      title: '진행 상황을 알 수 있어요',
      description: '지금까지 얼마나 썼는지 볼 수 있어요.',
      placement: 'bottom',
      align: 'end',
    },
    {
      target: 'moves',
      title: '다시 쓰거나 건너뛸 수 있어요',
      description: '이전·다음 문장 버튼으로 오가요. 건너뛴 문장은 단계가 끝날 때 알려 드려요.',
      placement: 'top',
    },
    {
      target: 'stats',
      title: '정확도와 남은 문장을 알려줘요',
      description: '정확도는 처음 친 글자로 세요.',
      placement: 'top',
    },
  ],
  preview: {
    sectionOrder: 1,
    sectionTitle: '선사 시대부터 남북국 시대까지',
    sentences: [
      { text: '구석기 시대 사람들은 뗀석기를 쓰며 이동 생활을 하였다.' },
      { text: `${TYPED} 만들고 농경을 시작하였다.` },
      { text: '청동기 시대에 단군왕검이 고조선을 건국하였다.' },
    ],
    // 둘째 문장 "토기를"까지 친 상태
    cursor: { sentence: 1, offset: TYPED.length },
  },
};
