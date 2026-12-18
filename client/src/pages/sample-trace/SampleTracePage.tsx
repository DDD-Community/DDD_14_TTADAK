import { useNavigate } from '@tanstack/react-router';
import { useRef, useState } from 'react';

import {
  TraceEnd,
  TracePlayer,
  type TracePlayerHandle,
  writtenCellCount,
} from '@/features/transcription';
import { GuestHeader } from '@/pages/app-header/GuestHeader';
import { SampleExitDialog } from '@/pages/sample-trace/SampleExitDialog';
import { SAMPLE_TRACE_STUDY } from '@/pages/sample-trace/sampleStudy';

/**
 * 샘플 따라 쓰기 체험(Figma 0.2.2.1.1~0.2.2.1.11). 회차 목록(0.2.1) 없이 시작 화면에서 바로 들어온다.
 * 따라 쓰기 화면(`TraceStudyPage`)과 같은 보드를 쓰고, 서버를 부르지 않는다.
 * 헤더는 로그인하지 않은 헤더에 학습 단계 탭을 더한다.
 */
export const SampleTracePage = () => {
  const navigate = useNavigate();
  const playerRef = useRef<TracePlayerHandle>(null);
  const [exitOpen, setExitOpen] = useState(false);

  return (
    <div className="min-h-dvh">
      <GuestHeader currentStep="따라쓰기" />
      <main className="mx-auto w-full max-w-[1240px] px-5 pt-9 pb-20">
        <TracePlayer
          ref={playerRef}
          study={SAMPLE_TRACE_STUDY}
          // 내 자료 따라 쓰기와 따로 센다. 샘플에서 안내를 봐도 내 자료에서 처음 안내가 다시 보인다
          tutorialId="sample-trace"
          onExit={() => setExitOpen(true)}
          renderEnd={(state) => (
            // 샘플은 회차 목록이 없어 "회차 목록으로"를 뺀다(Figma 0.2.2.1.11)
            <TraceEnd
              sectionOrder={SAMPLE_TRACE_STUDY.sectionOrder}
              sectionTitle={SAMPLE_TRACE_STUDY.sectionTitle}
              writtenCharCount={writtenCellCount(state)}
              onStartNext={() => void navigate({ to: '/sample/blank' })}
            />
          )}
        />
      </main>
      <SampleExitDialog
        open={exitOpen}
        onOpenChange={setExitOpen}
        // 계속 쓰기·ESC로 닫으면 바로 이어서 칠 수 있게 입력 칸으로 돌아간다
        onResume={() => playerRef.current?.focusInput()}
      />
    </div>
  );
};
