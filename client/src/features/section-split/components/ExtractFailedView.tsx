import type { ReactNode } from 'react';

import { extractFailureMessage } from '@/features/section-split/lib/extractFailure';
import type { FailureReason } from '@/shared/api/generated/model';

type ExtractFailedViewProps = {
  reason: FailureReason | null;
  /** 내 자료로 돌아가는 링크 */
  backLink: ReactNode;
};

/**
 * 글 뽑기에 실패한 자료. 원문이 없어 다시 나누지 못하고 새로 올려야 한다(openapi `getMaterialStatus`).
 * Figma 화면이 없어 3.3의 배치에 위키 문구를 넣었다.
 */
export const ExtractFailedView = ({ reason, backLink }: ExtractFailedViewProps) => {
  const { title, description } = extractFailureMessage(reason);
  return (
    <section className="flex flex-col items-center gap-3.5 py-24 text-center">
      <h1 className="text-heading-40 font-bold text-primary">{title}</h1>
      <p className="text-caption-18 font-bold text-gray-600">{description}</p>
      <div className="mt-3">{backLink}</div>
    </section>
  );
};
