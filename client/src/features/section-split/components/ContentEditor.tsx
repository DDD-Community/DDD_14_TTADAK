import { type ReactNode, useEffect, useRef, useState } from 'react';

import { SplitHeading, type SplitSource } from '@/features/section-split/components/SplitHeading';
import { shake } from '@/features/section-split/lib/shake';
import {
  BLOCK_SAVE_OVER_MAX,
  clampTitle,
  type DraftItem,
  displayTitle,
  editParagraph,
  isOverMax,
  isTitleValid,
  mergeWithNext,
  renameItem,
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

/** 원문 상자(container) 안에서만 section이 맨 위에 오게 스크롤한다. 바깥 페이지는 움직이지 않는다. */
const scrollWithin = (
  container: HTMLElement | null,
  section: HTMLElement | undefined,
  behavior: ScrollBehavior,
) => {
  if (!container || !section || typeof container.scrollTo !== 'function') return;
  const top =
    section.getBoundingClientRect().top -
    container.getBoundingClientRect().top +
    container.scrollTop;
  container.scrollTo({ top, behavior });
};

const prefersReducedMotion = () =>
  typeof window.matchMedia === 'function' &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches;

/**
 * 직접 내용 수정하기(위키 3.2.6, Figma 12/17 수정본 섹션 1952:18812). 왼쪽은 회차 목록, 오른쪽은 자료 전체 원문이다.
 * 문단을 누르면 글자를 고치고, 같은 회차의 문단 사이에서 [여기서 나누기]로 회차를 나누며, 회차 구분선의 칩을 눌러
 * 제목을 고친다. 지금 회차가 1,800자를 넘으면 원문 상자를 빨갛게 알리고(1952:21604), 넘는 회차가 있으면 저장을 막는다.
 * Figma의 세로 막대 목록·구분선 끌기·휴지통·쪽 번호는 이번에 넣지 않았다.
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
  // 구분선 칩에서 제목을 고치고 있는 회차.
  const [renamingKey, setRenamingKey] = useState<string>();
  const sectionRefs = useRef(new Map<string, HTMLElement>());
  const scrollRef = useRef<HTMLDivElement>(null);
  // 목록을 눌러 옮기는 동안에는 스크롤 위치로 지금 회차를 바꾸지 않는다. 끝까지 못 내려가는 마지막 회차를 눌러도 그대로 둔다.
  const followScrollAfter = useRef(0);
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
  const selectedOver = selected !== undefined && isOverMax(selected);
  const totalChars = items.reduce((sum, item) => sum + item.charCount, 0);
  const saveBlocked = BLOCK_SAVE_OVER_MAX && items.some(isOverMax);

  const scrollToSection = (key: string, behavior: ScrollBehavior) =>
    scrollWithin(scrollRef.current, sectionRefs.current.get(key), behavior);

  // ⋯ 메뉴를 연 회차부터 보여 준다. 목록(initialItems)은 이 화면이 열려 있는 동안 바뀌지 않는다.
  const firstKey = initialItems[0]?.key;
  useEffect(() => {
    if (initialKey === firstKey) return;
    scrollWithin(scrollRef.current, sectionRefs.current.get(initialKey), 'auto');
  }, [initialKey, firstKey, scrollRef, sectionRefs]);

  const select = (key: string) => {
    setSelectedKey(key);
    followScrollAfter.current = Date.now() + 1000;
    scrollToSection(key, prefersReducedMotion() ? 'auto' : 'smooth');
  };

  /** 원문을 스크롤하면 맨 위에 걸친 회차를 지금 회차로 삼는다(Figma 스크롤스파이의 "현재 회차"). */
  const followScroll = () => {
    const container = scrollRef.current;
    if (!container || Date.now() < followScrollAfter.current) return;
    const containerTop = container.getBoundingClientRect().top;
    let current = items[0]?.key;
    for (const item of items) {
      const section = sectionRefs.current.get(item.key);
      if (section && section.getBoundingClientRect().top - containerTop <= 32) current = item.key;
    }
    if (current && current !== selectedKey) setSelectedKey(current);
  };

  const rename = (key: string, title: string) => {
    setItems((current) => renameItem(current, key, title));
    setRenamingKey(undefined);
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
            <Button disabled={saveBlocked} onClick={() => onSave(items)}>
              저장하기
            </Button>
          </>
        }
      />
      {/* Figma처럼 원문 상자는 화면 높이에 맞추고 상자 안에서 스크롤한다(1920×1080에서 684). */}
      <div className="flex flex-col gap-6 lg:h-[max(30rem,calc(100dvh-26.25rem))] lg:flex-row">
        <aside className="flex flex-col gap-6 lg:w-80 lg:shrink-0 lg:overflow-y-auto">
          <div className="flex items-center gap-2">
            <h2 className="text-caption-18 font-bold text-primary">회차</h2>
            <p className="text-caption-14 font-semibold text-tertiary">
              {items.length}회차 · {totalChars.toLocaleString('ko-KR')}자
            </p>
          </div>
          <ol aria-label="수정할 회차" className="flex flex-col gap-1.5">
            {items.map((item, index) => {
              const over = isOverMax(item);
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
        </aside>

        <section
          aria-label="원문"
          className={cn(
            'flex min-h-[30rem] min-w-0 flex-1 flex-col overflow-hidden rounded-24 bg-default lg:min-h-0',
            selectedOver ? 'border-2 border-error' : 'border border-default',
          )}
        >
          {/* Figma "사용 안내"(1952:21471). 글자를 고치는 중에는 연필 안내만 남긴다(1952:21802). */}
          <div
            className={cn(
              'flex flex-wrap items-center gap-x-6 gap-y-2 px-8 py-3 text-caption-14 font-semibold text-secondary',
              selectedOver ? 'bg-error-light' : 'bg-subtle',
            )}
          >
            <p className="flex items-center gap-1.5">
              <Icon src={iconPencil} className="size-4" />
              문단을 누르면 글자를 고칠 수 있어요
            </p>
            {!editing && (
              <p className="flex items-center gap-1.5">
                <Icon src={iconScissors} className="size-4.5" />
                문단 사이를 누르면 여기서 회차를 나눠요
              </p>
            )}
            {selected &&
              (selectedOver ? (
                <p className="ml-auto flex items-center gap-1.5 rounded-full border border-error bg-error-light px-3 py-1.5 whitespace-pre text-error">
                  <Icon src={iconCircleAlert} className="size-5" />
                  1800자까지만 나눌 수 있어요.{'  '}
                  {countLabel(selected.charCount)}
                </p>
              ) : (
                <p className="ml-auto rounded-full bg-subtle px-3 py-1.5">
                  {countLabel(selected.charCount)}
                </p>
              ))}
          </div>
          <div
            ref={scrollRef}
            onScroll={followScroll}
            className="flex min-h-0 flex-1 flex-col gap-2 overflow-y-auto px-8 py-6"
          >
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
                  className="flex flex-col"
                >
                  <SectionAnchor>
                    {renamingKey === item.key ? (
                      <ChipTitleEditor
                        order={order}
                        initialTitle={item.title}
                        onSubmit={(title) => rename(item.key, title)}
                        onCancel={() => setRenamingKey(undefined)}
                      />
                    ) : (
                      <button
                        type="button"
                        aria-label={`${order}회차 제목 고치기`}
                        onClick={() => {
                          setSelectedKey(item.key);
                          setRenamingKey(item.key);
                        }}
                        className="flex items-center gap-1.5 rounded-full bg-brand py-1.5 pr-3 pl-3.5 text-caption-14 font-bold whitespace-nowrap text-white outline-none focus-visible:ring-3 focus-visible:ring-accent"
                      >
                        {item.title.trim() === '' ? `${order}회차` : `${order}회차 | ${item.title}`}
                        <Icon src={iconPencil} className="size-3.5" />
                      </button>
                    )}
                  </SectionAnchor>
                  {paragraphs.map((paragraph, paragraphIndex) => (
                    <div key={paragraph.start}>
                      {paragraphIndex > 0 && (
                        <SplitHere
                          label={`${order}회차 ${paragraphIndex}번째 문단 뒤에서 나누기`}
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
                          className="block w-full cursor-text rounded-12 border-2 border-transparent px-3.5 py-1.5 text-left text-caption-14 font-semibold break-keep whitespace-pre-wrap text-primary outline-none focus-visible:ring-3 focus-visible:ring-accent"
                        >
                          {paragraph.text}
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              );
            })}
            {/* Figma "섹션 앵커/자료 끝"(1952:21596). 쪽 번호(p.N)는 그리지 않는다(SEC-19). */}
            <SectionAnchor className="pb-2">
              <p className="flex items-center gap-1.5 rounded-full bg-brand px-4 py-1.5 text-caption-14 font-bold whitespace-nowrap text-white">
                <Icon src={iconScissors} className="size-4" />
                자료 끝
              </p>
            </SectionAnchor>
          </div>
        </section>
      </div>
    </>
  );
};

/** 회차 구분선. Figma "섹션 앵커"(1952:21487): 주황 점선 사이에 칩. */
const SectionAnchor = ({ children, className }: { children: ReactNode; className?: string }) => (
  <div className={cn('flex items-center gap-3 pt-2 pb-3', className)}>
    <span aria-hidden className="flex-1 border-t-[1.5px] border-dashed border-brand" />
    {children}
    <span aria-hidden className="flex-1 border-t-[1.5px] border-dashed border-brand" />
  </div>
);

/**
 * 구분선 칩에서 고치는 회차 제목. Figma "회차 제목 (수정 중)"(1952:23954): 흰 바탕·주황 테두리, "n회차 |" 뒤에 입력.
 * 규칙은 회차 카드 제목(#110)과 같다. 1–30자, Enter나 칸 밖은 저장, ESC는 취소, 비면 저장하지 않고 0.4초 흔든다.
 */
const ChipTitleEditor = ({
  order,
  initialTitle,
  onSubmit,
  onCancel,
}: {
  order: number;
  initialTitle: string;
  onSubmit: (title: string) => void;
  onCancel: () => void;
}) => {
  const [value, setValue] = useState(initialTitle);
  const [error, setError] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);
  const boxRef = useRef<HTMLDivElement>(null);
  // Enter·ESC로 끝낸 뒤 칸이 사라지며 blur가 한 번 더 와도 두 번 처리하지 않는다.
  const finished = useRef(false);

  useEffect(() => {
    const element = inputRef.current;
    if (!element) return;
    element.focus();
    element.setSelectionRange(element.value.length, element.value.length);
  }, []);

  const submit = () => {
    if (finished.current) return;
    if (!isTitleValid(value)) {
      setError(true);
      shake(boxRef.current);
      return;
    }
    finished.current = true;
    onSubmit(value);
  };

  return (
    <div
      ref={boxRef}
      className={cn(
        'flex items-center gap-1.5 rounded-full border bg-default py-1.5 pr-3 pl-3.5 text-caption-14 font-medium whitespace-nowrap',
        error ? 'border-error' : 'border-brand',
      )}
    >
      <span className="text-brand">{order}회차</span>
      <span aria-hidden className="text-tertiary">
        |
      </span>
      <input
        ref={inputRef}
        aria-label={`${order}회차 제목`}
        aria-invalid={error || undefined}
        value={value}
        onChange={(event) => {
          setValue(clampTitle(event.target.value));
          if (error) setError(false);
        }}
        onKeyDown={(event) => {
          if (event.key === 'Enter' && !event.nativeEvent.isComposing) {
            event.preventDefault();
            submit();
          }
          if (event.key === 'Escape') {
            event.preventDefault();
            finished.current = true;
            onCancel();
          }
        }}
        onBlur={submit}
        className="field-sizing-content min-w-8 bg-transparent text-primary caret-black outline-none"
      />
    </div>
  );
};

/**
 * 문단 사이 12px 틈. Figma "원문/문단 사이 나누기"(1948:5863): 평소에는 왼쪽에 흐린 가위, 마우스를 올리거나
 * 키보드로 오면 회색 점선과 주황 테두리 [여기서 나누기]가 나타난다.
 */
const SplitHere = ({ label, onSplit }: { label: string; onSplit: () => void }) => (
  <button
    type="button"
    aria-label={label}
    onClick={onSplit}
    className="group relative block h-3 w-full outline-none before:absolute before:inset-x-0 before:-inset-y-1 before:content-['']"
  >
    <Icon
      src={iconScissors}
      className="absolute top-1/2 left-0 size-3.5 -translate-y-1/2 text-disabled group-hover:opacity-0 group-focus-visible:opacity-0"
    />
    <span className="pointer-events-none absolute inset-x-0 top-1/2 flex -translate-y-1/2 items-center gap-3 opacity-0 transition-opacity group-hover:opacity-100 group-focus-visible:opacity-100 motion-reduce:transition-none">
      <span className="flex-1 border-t-2 border-dashed border-gray-350" />
      <span className="flex items-center gap-1.5 rounded-full border border-brand bg-default px-4 py-1.5 text-caption-14 font-medium whitespace-nowrap text-brand group-hover:pointer-events-auto">
        <Icon src={iconScissors} className="size-4" />
        여기서 나누기
      </span>
      <span className="flex-1 border-t-2 border-dashed border-gray-350" />
    </span>
  </button>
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
      className="block w-full resize-none rounded-12 border-2 border-brand bg-default px-3.5 py-1.5 text-caption-14 font-semibold break-keep text-primary caret-brand outline-none field-sizing-content"
    />
  );
};
