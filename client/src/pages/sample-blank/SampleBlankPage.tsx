import { useNavigate } from '@tanstack/react-router';
import { useRef, useState } from 'react';

import {
  BlankPlayer,
  TraceEnd,
  type TracePlayerHandle,
  writtenCellCount,
} from '@/features/transcription';
import { GuestHeader } from '@/pages/app-header/GuestHeader';
import { SampleExitDialog } from '@/pages/sample-trace/SampleExitDialog';
import { SAMPLE_BLANK_STUDY } from '@/pages/sample-trace/sampleStudy';

/**
 * 샘플 빈칸 필사 체험(Figma 0.2.2.2.x). 샘플 따라 쓰기 완료에서 들어온다. 서버를 부르지 않고
 * 들어올 때마다 처음부터 한다. 건너뛴 문장이 남아도 단계 완료(0.2.2.2.10)를 보인다(0.2.2.2.11은 쓰지 않음).
 */
export const SampleBlankPage = () => {
  const navigate = useNavigate();
  const playerRef = useRef<TracePlayerHandle>(null);
  const [exitOpen, setExitOpen] = useState(false);

  return (
    <div className="min-h-dvh">
      <GuestHeader currentStep="빈칸" />
      <main className="mx-auto w-full max-w-[1240px] px-5 pt-9 pb-20">
        <BlankPlayer
          ref={playerRef}
          study={SAMPLE_BLANK_STUDY}
          tutorialId="sample-blank"
          onExit={() => setExitOpen(true)}
          renderEnd={(state) => (
            <TraceEnd
              step="blank"
              sectionOrder={SAMPLE_BLANK_STUDY.sectionOrder}
              sectionTitle={SAMPLE_BLANK_STUDY.sectionTitle}
              writtenCharCount={writtenCellCount(state)}
              onStartNext={() => void navigate({ to: '/sample/recall' })}
            />
          )}
        />
      </main>
      <SampleExitDialog
        open={exitOpen}
        onOpenChange={setExitOpen}
        onResume={() => playerRef.current?.focusInput()}
      />
    </div>
  );
};
