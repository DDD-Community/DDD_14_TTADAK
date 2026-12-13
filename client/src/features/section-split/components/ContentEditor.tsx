import { useEffect, useRef, useState } from 'react';

import { SplitHeading, type SplitSource } from '@/features/section-split/components/SplitHeading';
import {
  type DraftItem,
  displayTitle,
  editParagraph,
  mergeWithNext,
  SECTION_MAX_CHARS,
  splitItem,
  toParagraphs,
} from '@/features/section-split/model/draftSections';
import iconCircleAlert from '@/shared/assets/icon-circle-alert.svg';
import iconPencil from '@/shared/assets/icon-pencil.svg';
import iconScissors from '@/shared/assets/icon-scissors.svg';
import { cn } from '@/shared/lib/cn';
import { Button, dismissToast, Icon, toast } from '@/shared/ui';

export type ContentEditorProps = {
  /** 회차 확인 화면의 지금 목록. 이 화면은 사본을 고치고, 저장할 때만 돌려준다. */
  items: DraftItem[];
  /** 처음 고를 회차. ⋯ 메뉴를 연 회차다. */
  initialKey: string;
  source?: SplitSource;
  onSave: (items: DraftItem[]) => void;
  onCancel: () => void;
};

const countLabel = (charCount: number) =>
  `${charCount.toLocaleString('ko-KR')} / ${SECTION_MAX_CHARS.toLocaleString('ko-KR')}자`;

const prefersReducedMotion = () =>
  typeof window.matchMedia === 'function' &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches;

/**
 * 직접 내용 수정하기(위키 3.2.6, Figma 1198:47056·1198:47169·1198:47293). 왼쪽은 회차 목록,
 * 오른쪽은 자료 전체 원문이다. 문단을 누르면 글자를 고치고, 같은 회차의 문단 사이에서
 * [여기서 나누기]로 회차를 나눈다. 1,800자를 넘는 회차는 빨갛게 알리고(3.2.7), Figma처럼 저장은 막지 않는다.
 */
export const ContentEditor = ({
  items: initialItems,
  initialKey,
  source,
  onSave,
  onCancel,
}: ContentEditorProps) => {
  const [items, setItems] = useState(initialItems);
  const [selectedKey, setSelectedKey] = useState(initialKey);
  // 고치고 있는 문단. 한 번에 하나만 고친다.
  const [editing, setEditing] = useState<{ key: string; index: number }>();
  const sectionRefs = useRef(new Map<string, HTMLElement>());
  // 나누기 토스트. 이 화면을 떠나면 되돌릴 목록이 없으니 함께 닫는다.
  const splitToasts = useRef(new Set<number>());

  useEffect(() => {
    const toasts = splitToasts.current;
    return () => toasts.forEach(dismissToast);
  }, []);

  const selectedIndex = Math.max(
    items.findIndex((item) => item.key === selectedKey),
    0,
  );
  const selected = items[selectedIndex];
  const totalChars = items.reduce((sum, item) => sum + item.charCount, 0);

  const select = (key: string) => {
    setSelectedKey(key);
    sectionRefs.current.get(key)?.scrollIntoView({
      behavior: prefersReducedMotion() ? 'auto' : 'smooth',
      block: 'start',
    });
  };

  const saveParagraph = (key: string, index: number, text: string) => {
    setItems((current) => editParagraph(current, key, index, text));
    setEditing(undefined);
  };

  const split = (item: DraftItem, order: number, paragraphIndex: number) => {
    const next = splitItem(items, item.key, paragraphIndex);
    const backKey = next[next.findIndex((kept) => kept.key === item.key) + 1]?.key;
    if (next.length === items.length || !backKey) return;
    const paragraphs = toParagraphs(item.content);
    const separator = item.content.slice(
      paragraphs[paragraphIndex - 1]?.end,
      paragraphs[paragraphIndex]?.start,
    );
    setItems(next);
    // 되돌리기는 나눈 두 회차만 다시 합친다. 그 뒤에 고친 글자나 다른 나누기는 남는다.
    const id = toast({
      message: `${order}회차를 2개로 나눴어요`,
      action: {
        label: '되돌리기',
        onClick: () => {
          splitToasts.current.delete(id);
          setItems((current) => mergeWithNext(current, item.key, backKey, separator));
          setSelectedKey(item.key);
        },
      },
    });
    splitToasts.current.add(id);
  };

  return (
    <>
      <SplitHeading
        title="직접 내용 수정하기"
        description="문단 사이를 눌러 회차를 나누고, 잘못 들어간 글자는 문단을 눌러 바로 고칠 수 있어요."
        source={source}
        actions={
          <>
            <Button variant="secondary" onClick={onCancel}>
              취소하기
            </Button>
            <Button onClick={() => onSave(items)}>저장하기</Button>
          </>
        }
      />
      <div className="relative flex flex-col gap-6 lg:flex-row lg:items-start">
        <aside className="flex flex-col gap-6 lg:sticky lg:top-6 lg:w-80 lg:shrink-0">
          <div className="flex items-center gap-2">
            <h2 className="text-caption-18 font-bold text-primary">회차</h2>
            <p className="text-caption-14 font-semibold text-tertiary">
              {items.length}회차 · {totalChars.toLocaleString('ko-KR')}자
            </p>
          </div>
          <ol aria-label="수정할 회차" className="flex flex-col gap-1.5">
            {items.map((item, index) => {
              const over = item.charCount > SECTION_MAX_CHARS;
              const current = item.key === selected?.key;
              return (
                <li key={item.key}>
                  <button
                    type="button"
                    aria-current={current ? 'true' : undefined}
                    onClick={() => select(item.key)}
                    className={cn(
                      'flex w-full flex-col items-start gap-2 rounded-16 bg-default px-5 py-4 text-left',
                      current ? 'border-2 border-brand' : 'border border-default',
                    )}
                  >
                    <span className="rounded-full bg-brand-light px-2 py-0.5 text-caption-12 font-semibold text-brand">
                      {index + 1}회차
                    </span>
                    <span className="text-caption-18 font-bold break-keep text-primary">
                      {displayTitle(item, index)}
                    </span>
                    <span className="flex w-full items-center gap-3">
                      <span className="h-1.5 flex-1 overflow-hidden rounded-full bg-subtle">
                        <span
                          className={cn(
                            'block h-full rounded-full',
                            over ? 'bg-error' : 'bg-brand',
                          )}
                          style={{
                            width: `${Math.min(item.charCount / SECTION_MAX_CHARS, 1) * 100}%`,
                          }}
                        />
                      </span>
                      <span
                        className={cn(
                          'text-caption-12 font-semibold whitespace-nowrap',
                          over ? 'text-error' : 'text-tertiary',
                        )}
                      >
                        {countLabel(item.charCount)}
                      </span>
                    </span>
                  </button>
                </li>
              );
            })}
          </ol>
          <Notes className="min-[1700px]:hidden" />
        </aside>
        {/* Figma에서는 본문 1200 폭 오른쪽 밖(왼쪽 끝에서 19)에 있다. 그 자리가 남는 넓은 화면에서만 옮긴다. */}
        <Notes className="absolute top-0 left-full ml-5 hidden w-56 min-[1700px]:flex" />

        <section
          aria-label="원문"
          className="min-w-0 flex-1 rounded-16 border border-default bg-default"
        >
          {selected && (
            <header className="sticky top-0 z-10 flex flex-wrap items-center gap-3 rounded-t-16 border-b border-default bg-default px-5 py-4 sm:px-8 sm:py-5">
              <span className="rounded-full bg-brand-light px-2 py-0.5 text-caption-12 font-semibold text-brand">
                {selectedIndex + 1}회차
              </span>
              <h2 className="min-w-0 flex-1 text-title-20 font-bold break-keep text-primary">
                {displayTitle(selected, selectedIndex)}
              </h2>
              {selected.charCount > SECTION_MAX_CHARS ? (
                <p className="flex items-center gap-1.5 rounded-full border border-error bg-error-light px-3 py-1.5 text-caption-14 font-semibold text-error">
                  <Icon src={iconCircleAlert} className="size-5" />
                  1800자까지만 나눌 수 있어요. {countLabel(selected.charCount)}
                </p>
              ) : (
                <p className="rounded-full bg-subtle px-3 py-1.5 text-caption-14 font-semibold text-secondary">
                  {countLabel(selected.charCount)}
                </p>
              )}
            </header>
          )}
          <div className="flex flex-wrap items-center gap-x-6 gap-y-2 bg-subtle px-5 py-3 text-caption-14 font-semibold text-secondary sm:px-8">
            <p className="flex items-center gap-1.5">
              <Icon src={iconPencil} className="size-4" />
              문단을 누르면 글자를 고칠 수 있어요
            </p>
            <p className="flex items-center gap-1.5">
              <Icon src={iconScissors} className="size-4.5" />
              문단 사이를 누르면 여기서 회차를 나눠요
            </p>
          </div>
          <div className="flex flex-col px-3 py-6 sm:px-8">
            {items.map((item, index) => {
              const order = index + 1;
              const paragraphs = toParagraphs(item.content);
              return (
                <div
                  key={item.key}
                  ref={(element) => {
                    if (element) sectionRefs.current.set(item.key, element);
                    else sectionRefs.current.delete(item.key);
                  }}
                  className="scroll-mt-24"
                >
                  {index > 0 && (
                    <Boundary
                      label={
                        item.title.trim() === '' ? `${order}회차` : `${order}회차 · ${item.title}`
                      }
                    />
                  )}
                  {paragraphs.map((paragraph, paragraphIndex) => (
                    <div key={paragraph.start}>
                      {paragraphIndex > 0 && (
                        <SplitHere
                          label={`${order}회차 ${paragraphIndex}번째 문단 뒤에서 나누기`}
                          over={item.charCount > SECTION_MAX_CHARS}
                          onSplit={() => split(item, order, paragraphIndex)}
                        />
                      )}
                      {editing?.key === item.key && editing.index === paragraphIndex ? (
                        <ParagraphEditor
                          label={`${order}회차 ${paragraphIndex + 1}번째 문단`}
                          initialText={paragraph.text}
                          onSave={(text) => saveParagraph(item.key, paragraphIndex, text)}
                          onCancel={() => setEditing(undefined)}
                        />
                      ) : (
                        <button
                          type="button"
                          aria-label={`${order}회차 ${paragraphIndex + 1}번째 문단 고치기`}
                          onClick={() => {
                            setSelectedKey(item.key);
                            setEditing({ key: item.key, index: paragraphIndex });
                          }}
                          className="block w-full cursor-text rounded-12 border-2 border-transparent px-3.5 py-1.5 text-left text-caption-18 font-bold break-keep whitespace-pre-wrap text-primary outline-none hover:bg-subtle focus-visible:ring-3 focus-visible:ring-accent"
                        >
                          {paragraph.text}
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              );
            })}
            <Boundary label="자료 끝" />
          </div>
        </section>
      </div>
    </>
  );
};

/** 회차가 바뀌는 자리. Figma "다음 회차 경계". */
const Boundary = ({ label }: { label: string }) => (
  <div className="flex items-center gap-3 py-2">
    <span className="flex-1 border-t border-strong" />
    <span className="text-caption-14 font-semibold text-tertiary">{label}</span>
    <span className="flex-1 border-t border-strong" />
  </div>
);

/**
 * 문단 사이의 [여기서 나누기]. 평소에는 틈만 보이고, 마우스를 올리거나 키보드로 오면
 * 점선과 버튼이 나타난다(Figma 컴포넌트 "원문 편집 / 문단" 설명).
 */
const SplitHere = ({
  label,
  over,
  onSplit,
}: {
  label: string;
  /** 회차가 1,800자를 넘으면 빨간 점선·버튼으로 나누기를 권한다(Figma 3.2.7). */
  over: boolean;
  onSplit: () => void;
}) => (
  <button
    type="button"
    aria-label={label}
    onClick={onSplit}
    className="group relative block h-4 w-full focus-visible:outline-none"
  >
    <span className="absolute inset-x-0 top-1/2 flex -translate-y-1/2 items-center gap-3 opacity-0 transition-opacity group-hover:opacity-100 group-focus-visible:opacity-100 motion-reduce:transition-none">
      <span
        className={cn(
          'flex-1 border-t-[1.5px] border-dashed',
          over ? 'border-error' : 'border-brand',
        )}
      />
      <span
        className={cn(
          'flex items-center gap-1.5 rounded-full px-4 py-1.5 text-caption-14 font-medium whitespace-nowrap text-white',
          over ? 'bg-error' : 'bg-brand',
        )}
      >
        <Icon src={iconScissors} className="size-4" />
        여기서 나누기
      </span>
      <span
        className={cn(
          'flex-1 border-t-[1.5px] border-dashed',
          over ? 'border-error' : 'border-brand',
        )}
      />
    </span>
  </button>
);

/** 오른쪽 위 "알아 두세요". Figma 1198:47280. */
const Notes = ({ className }: { className?: string }) => (
  <div
    className={cn(
      'flex flex-col gap-2 rounded-16 bg-subtle px-5 py-4 text-caption-14 font-semibold',
      className,
    )}
  >
    <p className="text-primary">알아 두세요</p>
    <p className="text-secondary">· 문단 사이에서만 나눌 수 있어요.</p>
    <p className="text-secondary">· 한 회차는 1,800자까지예요.</p>
  </div>
);

/**
 * 고치는 중인 문단. Figma 컴포넌트 "원문 편집 / 문단" 설명의 편집 상태: 주황 테두리, 흰 배경.
 * Enter나 칸 밖을 누르면 저장하고 ESC는 고치기 전으로 돌린다. 줄바꿈은 문단을 나누는 표시라 넣지 않는다.
 */
const ParagraphEditor = ({
  label,
  initialText,
  onSave,
  onCancel,
}: {
  label: string;
  initialText: string;
  onSave: (text: string) => void;
  onCancel: () => void;
}) => {
  const [text, setText] = useState(initialText);
  const ref = useRef<HTMLTextAreaElement>(null);
  // Enter·ESC로 끝낸 뒤 칸이 사라지며 blur가 한 번 더 와도 두 번 처리하지 않는다.
  const finished = useRef(false);
  const finish = (save: boolean) => {
    if (finished.current) return;
    finished.current = true;
    if (save) onSave(text);
    else onCancel();
  };

  // 문단을 누르자마자 고칠 수 있게 포커스를 두고 커서를 끝에 둔다.
  useEffect(() => {
    const element = ref.current;
    if (!element) return;
    element.focus();
    element.setSelectionRange(element.value.length, element.value.length);
  }, []);

  return (
    <textarea
      ref={ref}
      aria-label={label}
      value={text}
      rows={1}
      onChange={(event) => setText(event.target.value.replace(/[\r\n]+/g, ' '))}
      onKeyDown={(event) => {
        if (event.key === 'Enter' && !event.nativeEvent.isComposing) {
          event.preventDefault();
          finish(true);
        }
        if (event.key === 'Escape') {
          event.preventDefault();
          finish(false);
        }
      }}
      onBlur={() => finish(true)}
      className="block w-full resize-none rounded-12 border-2 border-brand bg-default px-3.5 py-1.5 text-caption-18 font-bold break-keep text-primary caret-brand outline-none field-sizing-content"
    />
  );
};
