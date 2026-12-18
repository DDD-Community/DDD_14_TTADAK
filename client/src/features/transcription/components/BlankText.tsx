import type { ReactNode } from 'react';

import {
  BLANK_HIDDEN_CLASS,
  BLANK_LINE_CLASS,
} from '@/features/transcription/components/blankClass';
import type { SourceBlank } from '@/features/transcription/model/blank/blankCells';

/** 낭독기에 빈칸 자리를 알린다. 가린 글자 대신 읽힌다 */
export const BlankLabel = () => <span className="sr-only">빈칸</span>;

/**
 * 지금 문장이 아닌 빈칸 문장(Figma 0.2.2.2.2). 쓴 문장은 정답을 밑줄과 함께 보이고,
 * 안 쓴 문장(뒤 문장·건너뛴 앞 문장)은 빈칸 자리를 원문 폭의 빈 밑줄로 가린다.
 */
export const BlankText = ({
  text,
  blanks,
  revealed,
}: {
  text: string;
  blanks: SourceBlank[];
  /** 쓴 문장이면 정답을 보인다 */
  revealed: boolean;
}) => {
  const parts: ReactNode[] = [];
  let last = 0;
  for (const { start, end } of blanks) {
    if (start > last) parts.push(text.slice(last, start));
    const answer = text.slice(start, end);
    parts.push(
      revealed ? (
        <span key={start} className={BLANK_LINE_CLASS}>
          {answer}
        </span>
      ) : (
        <span key={start}>
          <BlankLabel />
          <span aria-hidden className={BLANK_HIDDEN_CLASS}>
            {answer}
          </span>
        </span>
      ),
    );
    last = end;
  }
  if (last < text.length) parts.push(text.slice(last));
  return <>{parts}</>;
};
