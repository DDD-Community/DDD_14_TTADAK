import { createFileRoute } from '@tanstack/react-router';

import { SampleBlankPage } from '@/pages/sample-blank/SampleBlankPage';

/** 샘플 빈칸 필사 체험(Figma 0.2.2.2.x). 로그인 없이 들어오고 기록을 남기지 않는다. */
export const Route = createFileRoute('/sample/blank')({
  component: SampleBlankPage,
});
