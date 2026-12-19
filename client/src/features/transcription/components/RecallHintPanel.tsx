import { useId } from 'react';

import iconLightbulb from '@/shared/assets/icon-lightbulb.svg';
import { cn } from '@/shared/lib/cn';
import { initialConsonants } from '@/shared/lib/korean';
import { Button, Icon } from '@/shared/ui';

type Props = {
  open: boolean;
  onToggle: () => void;
  keywords: string[];
  /** 지금 문장 원문. 첫 자음 힌트를 만든다 */
  sentenceText: string;
  /** 지금 문장에 쓴 글. 쓴 어절 수만큼 첫 자음을 흐리게 둔다(Figma 0.2.2.3.3) */
  writtenText: string;
  peeksLeft: number;
  peeking: boolean;
  onPeek: () => void;
};

const Kbd = () => (
  <kbd className="rounded-4 border border-strong bg-default px-1.5 py-0.5 font-sans text-caption-12 font-semibold text-secondary">
    Tab
  </kbd>
);

const words = (text: string) => text.trim().split(/\s+/u).filter(Boolean);

/**
 * 백지 힌트 창(Figma 0.2.2.3.2 접힘, 0.2.2.3.3 펼침, 위키 LOG-1004). 접히면 힌트·Tab·남은 횟수만,
 * 펼치면 핵심 키워드(없으면 줄을 뺌)·첫 자음 힌트(횟수 제한 없음)·[원문 3초 보기]와 남은 횟수를 보인다.
 * 입력 칸에서 Tab으로 열고 닫는다. DOM에서 입력 칸 앞에 두어 Shift+Tab으로 [원문 3초 보기]에 닿는다.
 */
export const RecallHintPanel = ({
  open,
  onToggle,
  keywords,
  sentenceText,
  writtenText,
  peeksLeft,
  peeking,
  onPeek,
}: Props) => {
  const bodyId = useId();
  const consonantWords = words(initialConsonants(sentenceText));
  const writtenCount = Math.min(words(writtenText).length, consonantWords.length);

  if (!open) {
    return (
      <div className="flex flex-col items-center gap-2">
        <button
          type="button"
          data-tutorial="hint"
          aria-expanded={false}
          onClick={onToggle}
          className="flex w-20 flex-col items-center gap-1 rounded-20 border-2 border-brand-soft bg-default px-3 py-3"
        >
          <Icon src={iconLightbulb} className="size-6 text-brand" />
          <span className="text-caption-14 font-bold text-primary">힌트</span>
          <Kbd />
        </button>
        <p className="text-caption-12 text-tertiary">{peeksLeft}번 남음</p>
      </div>
    );
  }

  return (
    <section
      aria-label="힌트"
      className="flex w-full flex-col rounded-20 border-2 border-brand-soft bg-default p-5 md:w-[288px]"
    >
      <button
        type="button"
        aria-expanded
        aria-controls={bodyId}
        onClick={onToggle}
        className="flex items-center justify-between"
      >
        <span className="flex items-center gap-1.5 text-caption-16 font-bold text-primary">
          <Icon src={iconLightbulb} className="size-5 text-brand" />
          힌트
        </span>
        <span className="flex items-center gap-1 text-caption-12 text-tertiary">
          <Kbd />
          닫기
        </span>
      </button>
      <div id={bodyId} className="mt-5 flex flex-col">
        {keywords.length > 0 && (
          <div data-tutorial="hint-keywords">
            <p className="text-caption-12 font-semibold text-tertiary">핵심 키워드</p>
            <ul className="mt-2 flex flex-wrap gap-1.5">
              {keywords.map((keyword) => (
                <li
                  key={keyword}
                  className="rounded-full bg-brand-light px-3 py-1 text-caption-14 font-semibold text-brand"
                >
                  {keyword}
                </li>
              ))}
            </ul>
          </div>
        )}
        {/* 처음 안내가 키워드·첫 자음·원문 보기를 하나씩 가리키도록 묶는다(Figma 0.2.2.3.1.2) */}
        <div data-tutorial="hint-initials" className={cn(keywords.length > 0 && 'mt-5')}>
          <p className="text-caption-12 font-semibold text-tertiary">첫 자음 힌트</p>
          <p className="mt-2 text-caption-16 font-bold tracking-[0.2em] break-keep">
            {consonantWords.map((word, index) => (
              <span key={index} className={index < writtenCount ? 'text-disabled' : 'text-primary'}>
                {word}{' '}
              </span>
            ))}
          </p>
        </div>
        <hr className="my-5 border-default" />
        <div data-tutorial="hint-peek" className="flex flex-col">
          <Button variant="secondary" disabled={peeksLeft === 0 || peeking} onClick={onPeek}>
            원문 3초 보기
          </Button>
          <p
            className={cn(
              'mt-3 text-caption-12',
              peeksLeft === 0 ? 'font-semibold text-error' : 'text-tertiary',
            )}
          >
            남은 원문 보기 {peeksLeft}번
          </p>
        </div>
      </div>
    </section>
  );
};
