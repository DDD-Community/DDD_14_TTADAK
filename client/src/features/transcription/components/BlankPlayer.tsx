import { BLANK_TUTORIAL } from '@/features/transcription/components/blankTutorial';
import {
  TracePlayer,
  type TracePlayerProps,
} from '@/features/transcription/components/TracePlayer';

export type BlankPlayerProps = Omit<TracePlayerProps, 'guide' | 'inputLabel'>;

/**
 * 빈칸 필사 본문(Figma 0.2.2.2.2, 위키 TRN-16 C안). 빈칸까지 문장 전체를 다시 친다.
 * 판정·진행·정확도·이동·처음 안내는 따라 쓰기와 같아 `TracePlayer`를 쓰고, 문장의 `blanks` 자리만 가려 그린다.
 * 틀린 채로 [다음 문장]을 눌러 넘어갈 수 있고, 정답은 어디에도 보이지 않는다. 서버를 부르지 않는다.
 * 건너뛴 문장이 남아도 단계 완료 화면으로 간다(Figma 0.2.2.2.11은 쓰지 않음).
 */
export const BlankPlayer = ({ tutorial = BLANK_TUTORIAL, ...props }: BlankPlayerProps) => (
  <TracePlayer
    {...props}
    tutorial={tutorial}
    guide="빈칸을 포함해 전체 내용을 채워보세요."
    inputLabel="빈칸 필사할 글"
  />
);
