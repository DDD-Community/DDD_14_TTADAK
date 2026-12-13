import { type ChangeEvent, useId, useRef, useState } from 'react';

import { MAX_TEXT_LENGTH, MIN_TEXT_LENGTH } from '@/features/upload/lib/pasteText';
import { countChars, formatCharCount } from '@/shared/lib/charCount';
import { cn } from '@/shared/lib/cn';

export type PasteTextFieldProps = {
  value: string;
  onChange: (value: string) => void;
};

/**
 * 텍스트 붙여넣기 입력 칸. Figma "텍스트 입력"(2.1.2 1234:21869·1234:22206), placeholder는 위키 2.1.2.
 * 높이 320에서 글을 따라 480까지 늘고, 그 뒤로는 안쪽에서 스크롤한다. 더 내릴 글이 있으면 아래를 흐리게 덮는다.
 * 글자 수는 칸 안 왼쪽 아래에 둔다. 100,000자를 넘으면 위키 2.1.2 문구로 바꾸고 칸을 오류 색으로 그린다.
 */
export const PasteTextField = ({ value, onChange }: PasteTextFieldProps) => {
  const textareaRef = useRef<HTMLTextAreaElement>(null);
  const countId = useId();
  const [moreBelow, setMoreBelow] = useState(false);
  const count = countChars(value);
  const tooLong = count > MAX_TEXT_LENGTH;
  const tooShort = count > 0 && count < MIN_TEXT_LENGTH;

  const updateMoreBelow = () => {
    const node = textareaRef.current;
    if (!node) return;
    setMoreBelow(node.scrollTop + node.clientHeight < node.scrollHeight - 1);
  };

  // 글을 따라 칸을 늘린다. 높이를 비운 뒤 재야 글을 지웠을 때 다시 줄어든다. 칸의 max-h가 480에서 멈춘다.
  // 글은 이 칸에서만 바뀌므로 입력할 때 잰다.
  const handleChange = (event: ChangeEvent<HTMLTextAreaElement>) => {
    const node = event.currentTarget;
    node.style.height = 'auto';
    node.style.height = `${node.scrollHeight}px`;
    updateMoreBelow();
    onChange(node.value);
  };

  return (
    <div
      className={cn(
        'relative flex max-h-120 min-h-80 flex-col gap-4 overflow-hidden rounded-20 border bg-default p-6 focus-within:border-brand',
        tooLong ? 'border-error focus-within:border-error' : 'border-default',
      )}
    >
      <textarea
        ref={textareaRef}
        aria-label="붙여넣을 내용"
        aria-invalid={tooLong || undefined}
        aria-describedby={countId}
        placeholder="외울 내용을 붙여넣으세요"
        value={value}
        rows={1}
        className="block min-h-0 w-full flex-auto resize-none overflow-y-auto bg-transparent text-caption-16 font-semibold text-primary outline-none placeholder:text-tertiary"
        onChange={handleChange}
        onScroll={updateMoreBelow}
      />
      {/* Figma "아래 흐림": 높이 104, 위는 투명, 45%부터 흰색. 글자 수가 그 위에 보인다. */}
      {moreBelow && (
        <div
          aria-hidden
          className="pointer-events-none absolute inset-x-0 bottom-0 h-26 bg-linear-to-b from-transparent via-white via-45% to-white"
        />
      )}
      <p
        id={countId}
        aria-live="polite"
        className={cn(
          'relative shrink-0 text-caption-14 font-semibold tabular-nums',
          tooLong ? 'text-error' : 'text-tertiary',
        )}
      >
        {tooLong
          ? `최대 ${MAX_TEXT_LENGTH.toLocaleString('ko-KR')}자까지 넣을 수 있어요`
          : tooShort
            ? `${formatCharCount(count)} · ${MIN_TEXT_LENGTH}자 이상 넣어 주세요`
            : formatCharCount(count)}
      </p>
    </div>
  );
};
