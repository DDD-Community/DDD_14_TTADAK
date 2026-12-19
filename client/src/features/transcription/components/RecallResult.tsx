import { type ReactNode, useEffect, useId, useMemo, useRef } from 'react';

import {
  compareRecall,
  type OriginalKind,
  type RecallToken,
  type WrittenKind,
} from '@/features/transcription/model/recall/compare';
import { countWrittenChars } from '@/features/transcription/model/recall/recall';
import { cn } from '@/shared/lib/cn';
import { formatCharCount } from '@/shared/lib/charCount';

export type RecallResultProps = {
  /** 문장마다 원문과 쓴 글. 안 쓴 문장은 빈 글이다 */
  sentences: { seq: number; text: string; written: string }[];
  /** "내가 쓴 글" 카드 아래 버튼(Figma [백지 다시하기]) */
  writtenAction?: ReactNode;
  /** "고친 글" 카드 아래 버튼(Figma [로그인하기]) */
  correctedAction?: ReactNode;
};

// 다름·빠짐은 빨강(셈), 표기·띄어쓰기만 다르면 점선(세지 않음, LOG-1007). 더함은 표시하지 않는다
const TOKEN_CLASS: Record<OriginalKind | WrittenKind, string> = {
  same: '',
  form: 'underline decoration-dotted decoration-(--text-color-tertiary) underline-offset-4',
  spacing: 'underline decoration-dotted decoration-(--text-color-tertiary) underline-offset-4',
  diff: 'text-error',
  missing: 'text-error',
  extra: '',
};

const Tokens = ({ tokens }: { tokens: RecallToken<OriginalKind | WrittenKind>[] }) =>
  tokens.map((token, index) => (
    <span key={index}>
      {index > 0 && ' '}
      <span className={TOKEN_CLASS[token.kind]}>{token.text}</span>
    </span>
  ));

const CARD_CLASS =
  'flex min-h-[480px] flex-col rounded-32 border-[1.5px] border-orange-150 bg-default px-6 py-8 md:min-h-[741px] md:px-9 md:py-10';

/**
 * 백지 쓰기 결과(Figma 0.2.2.3.12, 위키 LOG-1006–1009). "내가 쓴 글"과 "고친 글"을 나란히 두고 아래에 오답 노트를 둔다.
 * 비교는 어절 단위라 다른 어절 전체를 빨갛게 보인다. 안 쓴 문장은 고친 글에서 흐리게 보이고 따로 센다(LOG-1008).
 * 점수·정답률은 보이지 않는다(LOG-1009).
 */
export const RecallResult = ({ sentences, writtenAction, correctedAction }: RecallResultProps) => {
  const result = useMemo(
    () => compareRecall(sentences.map(({ text, written }) => ({ text, written }))),
    [sentences],
  );
  const titleId = useId();
  const titleRef = useRef<HTMLHeadingElement>(null);
  useEffect(() => {
    titleRef.current?.focus();
  }, []);

  const writtenSentences = sentences.filter((sentence) => sentence.written.trim() !== '');
  const charCount = countWrittenChars(writtenSentences.map((sentence) => sentence.written));

  return (
    // 띄어쓰기 없이 긴 글도 카드 폭에서 줄을 넘긴다(break-keep만으로는 카드 밖으로 삐져나간다)
    <section aria-labelledby={titleId} className="flex flex-col break-keep wrap-anywhere">
      <h1
        id={titleId}
        ref={titleRef}
        tabIndex={-1}
        className="text-heading-32 font-bold text-primary outline-none"
      >
        백지 쓰기 결과
      </h1>
      <p className="mt-2 text-caption-16 text-secondary">
        틀린 부분을 확인하고 한 번 더 써 보세요.
      </p>
      <div className="mt-8 grid gap-5 md:grid-cols-2">
        <div className={CARD_CLASS}>
          <div className="flex items-baseline justify-between gap-3">
            <h2 className="text-title-20 font-bold text-primary">내가 쓴 글</h2>
            <p className="text-caption-14 text-tertiary">
              {writtenSentences.length}문장 · {formatCharCount(charCount)}
            </p>
          </div>
          <div className="mt-6 flex flex-col gap-2 text-caption-18 font-bold text-primary">
            {result.sentences.map((sentence, index) =>
              sentence.skipped ? null : (
                <p key={sentences[index].seq}>
                  <Tokens tokens={sentence.written} />
                </p>
              ),
            )}
          </div>
          {writtenAction && <div className="mt-auto pt-8">{writtenAction}</div>}
        </div>
        <div className={CARD_CLASS}>
          <h2 className="text-title-20 font-bold text-primary">고친 글</h2>
          <div className="mt-6 flex flex-col gap-2 text-caption-18 font-bold text-primary">
            {result.sentences.map((sentence, index) => (
              <p key={sentences[index].seq} className={cn(sentence.skipped && 'text-disabled')}>
                {sentence.skipped ? (
                  <>
                    <span className="sr-only">쓰지 않은 문장: </span>
                    {sentences[index].text}
                  </>
                ) : (
                  <Tokens tokens={sentence.original} />
                )}
              </p>
            ))}
          </div>
          <hr className="my-6 border-default" />
          <h2 className="flex items-baseline gap-2 text-title-20 font-bold text-primary">
            오답 노트 <span className="text-brand">{result.wrongCount}</span>
            {result.skippedCount > 0 && (
              <span className="text-caption-14 font-semibold text-tertiary">
                · 쓰지 않은 문장 {result.skippedCount}개
              </span>
            )}
          </h2>
          {result.notes.length === 0 ? (
            <p className="mt-4 text-caption-16 text-secondary">틀린 곳이 없어요.</p>
          ) : (
            <ol aria-label="오답 노트" className="mt-4 flex flex-col gap-2">
              {result.notes.map((note, index) => (
                <li
                  key={index}
                  className="flex items-center gap-3 rounded-12 bg-subtle px-4 py-3 text-caption-14 font-semibold"
                >
                  <span
                    aria-hidden
                    className="flex size-5 shrink-0 items-center justify-center rounded-full bg-error text-caption-12 text-white"
                  >
                    {index + 1}
                  </span>
                  <span className="min-w-0 text-tertiary">{note.written ?? '빠짐'}</span>
                  <span aria-hidden className="text-tertiary">
                    →
                  </span>
                  <span className="sr-only">고친 글:</span>
                  <span className="max-w-1/2 shrink-0 text-error">{note.original}</span>
                </li>
              ))}
            </ol>
          )}
          {correctedAction && (
            <div className="mt-auto flex justify-end pt-8">{correctedAction}</div>
          )}
        </div>
      </div>
    </section>
  );
};
