import { createFileRoute } from '@tanstack/react-router';

import { SampleTracePage } from '@/pages/sample-trace/SampleTracePage';

/** 샘플 따라 쓰기 체험(Figma 0.2.2.1.x). 로그인 없이 들어오고 기록을 남기지 않는다. */
export const Route = createFileRoute('/sample/trace')({
  component: SampleTracePage,
});
