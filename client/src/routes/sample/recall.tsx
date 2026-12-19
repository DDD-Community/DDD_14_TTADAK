import { createFileRoute } from '@tanstack/react-router';

import { SampleRecallPage } from '@/pages/sample-recall/SampleRecallPage';

/** 샘플 백지 필사 체험(Figma 0.2.2.3.x). 로그인 없이 들어오고 기록을 남기지 않는다. */
export const Route = createFileRoute('/sample/recall')({
  component: SampleRecallPage,
});
