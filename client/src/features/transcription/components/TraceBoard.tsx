import { useLastOpenedSeqSaver } from '@/features/transcription/api/useLastOpenedSeqSaver';
import type { TraceStudy } from '@/features/transcription/api/useTraceStudyQuery';
import { useWrittenCharCount } from '@/features/transcription/api/useWrittenCharCount';
import { TraceEnd } from '@/features/transcription/components/TraceEnd';
import {
  TracePlayer,
  type TracePlayerProps,
} from '@/features/transcription/components/TracePlayer';

export type TraceBoardProps = {
  study: TraceStudy;
  /** ✕를 눌렀다. 이어 하기 위치는 보드가 남긴다. 지금 연 문장 seq를 넘긴다 */
  onExit: (openedSeq: number) => void;
  /** 단계 완료 화면의 회차 목록으로 */
  onGoToList: () => void;
  /** 단계 완료 화면의 빈칸 필사 시작하기. 없으면 누를 수 없다 */
  onStartNext?: () => void;
} & Pick<TracePlayerProps, 'onMatched' | 'tutorial'>;

type EndProps = Pick<TraceBoardProps, 'study' | 'onGoToList' | 'onStartNext'>;

// 완료 화면에 들어올 때 쓴 글자 수를 받는다. 열 때 이미 끝난 판은 다시 부르면 409라 열 때 받은 값을 쓴다
const ServerTraceEnd = ({ study, onGoToList, onStartNext }: EndProps) => {
  const writtenCharCount = useWrittenCharCount(
    study.studyRecordId,
    study.sentences,
    !study.completed,
  );
  return (
    <TraceEnd
      sectionOrder={study.sectionOrder}
      sectionTitle={study.sectionTitle}
      // 받는 중이면 undefined, 실패하면 null로 넘겨 글자 수 칸을 숨긴다
      writtenCharCount={
        study.completed
          ? study.writtenCharCount
          : writtenCharCount.isError
            ? null
            : writtenCharCount.data
      }
      onGoToList={onGoToList}
      onStartNext={onStartNext}
    />
  );
};

/** 서버에서 연 따라 쓰기 판(Figma 4.1.x). 이어 하기 위치를 남기고, 완료 화면에서 쓴 글자 수를 받는다. */
export const TraceBoard = ({
  study,
  onExit,
  onGoToList,
  onStartNext,
  onMatched,
  tutorial,
}: TraceBoardProps) => {
  const saveOpenedSeq = useLastOpenedSeqSaver(study.studyRecordId, study.lastOpenedSeq);
  return (
    <TracePlayer
      study={study}
      tutorialId="trace"
      tutorial={tutorial}
      onOpened={saveOpenedSeq}
      onMatched={onMatched}
      onExit={(seq) => {
        saveOpenedSeq(seq);
        onExit(seq);
      }}
      renderEnd={() => (
        <ServerTraceEnd study={study} onGoToList={onGoToList} onStartNext={onStartNext} />
      )}
    />
  );
};
