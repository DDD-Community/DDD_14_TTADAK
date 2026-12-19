import { Link } from '@tanstack/react-router';
import { useRef, useState } from 'react';

import {
  RecallEnd,
  recallCharCount,
  RecallPlayer,
  RecallResult,
  type RecallState,
  type TracePlayerHandle,
} from '@/features/transcription';
import { GuestHeader } from '@/pages/app-header/GuestHeader';
import { SampleExitDialog } from '@/pages/sample-trace/SampleExitDialog';
import { SAMPLE_RECALL_STUDY } from '@/pages/sample-trace/sampleStudy';
import { buttonClassName, Button } from '@/shared/ui';

type Phase =
  { name: 'write' } | { name: 'end'; state: RecallState } | { name: 'result'; state: RecallState };

/**
 * 샘플 백지 필사 체험(Figma 0.2.2.3.x). 샘플 빈칸 완료에서 들어온다. 서버를 부르지 않는다.
 * 쓰기 → [완료하기] → 단계 완료(0.2.2.3.11, 잠깐 뒤 넘어감) → 결과(0.2.2.3.12).
 * 결과의 [백지 다시하기]는 백지를 처음부터, [로그인하기]는 로그인 화면으로 간다.
 */
export const SampleRecallPage = () => {
  const playerRef = useRef<TracePlayerHandle>(null);
  const [exitOpen, setExitOpen] = useState(false);
  const [phase, setPhase] = useState<Phase>({ name: 'write' });

  return (
    <div className="min-h-dvh">
      <GuestHeader currentStep="백지" />
      <main className="mx-auto w-full max-w-[1240px] px-5 pt-9 pb-20">
        {phase.name === 'write' && (
          <RecallPlayer
            ref={playerRef}
            study={SAMPLE_RECALL_STUDY}
            tutorialId="sample-recall"
            onExit={() => setExitOpen(true)}
            onComplete={(state) => setPhase({ name: 'end', state })}
          />
        )}
        {phase.name === 'end' && (
          <RecallEnd
            sectionOrder={SAMPLE_RECALL_STUDY.sectionOrder}
            sectionTitle={SAMPLE_RECALL_STUDY.sectionTitle}
            writtenCharCount={recallCharCount(phase.state)}
            onDone={() => setPhase({ name: 'result', state: phase.state })}
          />
        )}
        {phase.name === 'result' && (
          <RecallResult
            sentences={phase.state.sentences.map(({ seq, text }) => ({
              seq,
              text,
              written: phase.state.texts[seq] ?? '',
            }))}
            writtenAction={
              <Button
                variant="secondary"
                // 쓰기 화면이 새로 그려지며 판도 처음부터 시작한다
                onClick={() => setPhase({ name: 'write' })}
              >
                백지 다시하기
              </Button>
            }
            correctedAction={
              <Link to="/login" className={buttonClassName()}>
                로그인하기
              </Link>
            }
          />
        )}
      </main>
      <SampleExitDialog
        open={exitOpen}
        onOpenChange={setExitOpen}
        onResume={() => playerRef.current?.focusInput()}
      />
    </div>
  );
};
