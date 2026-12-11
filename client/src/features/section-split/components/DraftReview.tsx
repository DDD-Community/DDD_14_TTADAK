import { type KeyboardEvent, useId, useRef, useState } from 'react';
import { flushSync } from 'react-dom';

import { ContentEditor } from '@/features/section-split/components/ContentEditor';
import { SectionCard } from '@/features/section-split/components/SectionCard';
import { SplitHeading, type SplitSource } from '@/features/section-split/components/SplitHeading';
import { SplitSummary } from '@/features/section-split/components/SplitSummary';
import { useDragReorder } from '@/features/section-split/hooks/useDragReorder';
import {
  type DraftItem,
  displayTitle,
  fromDraft,
  moveItem,
  removeItem,
  renameItem,
  summarize,
} from '@/features/section-split/model/draftSections';
import type { GetDraft200 } from '@/shared/api/generated/model/getDraft200';
import iconPencil from '@/shared/assets/icon-pencil.svg';
import iconScissors from '@/shared/assets/icon-scissors.svg';
import iconTrash from '@/shared/assets/icon-trash.svg';
import { cn } from '@/shared/lib/cn';
import { objectParticle } from '@/shared/lib/korean';
import { Button, dialog, DropdownMenu, Icon, MoreButton, toast } from '@/shared/ui';

/** Alt+위 화살표는 -1, Alt+아래 화살표는 +1, 그 밖은 0. */
const moveStep = (event: KeyboardEvent) => {
  if (!event.altKey || event.ctrlKey || event.metaKey || event.shiftKey) return 0;
  if (event.key === 'ArrowUp') return -1;
  if (event.key === 'ArrowDown') return 1;
  return 0;
};

export type DraftReviewProps = {
  draft: NonNullable<GetDraft200>;
  source?: SplitSource;
  /** 전체 다시 나누기. 확인 창은 쓰는 곳이 띄운다. 없으면 버튼을 누를 수 없다. */
  onRegenerate?: () => void;
  /** 이대로 시작하기. 지금 화면의 회차 목록을 받는다. 없으면 버튼을 누를 수 없다. */
  onConfirm?: (items: DraftItem[]) => void;
  /** 확정 중이면 이대로 시작하기에 스피너를 보이고 두 버튼을 막는다. */
  confirming?: boolean;
};

/**
 * 회차 확인(위키 3.2, Figma 1198:46977). 초안을 화면 목록으로 받아 카드로 보여 준다.
 * 고친 목록은 이 화면에만 있고, 확정할 때 한 번에 보낸다(SEC-22). 회차가 하나면 짧은 자료라고 알린다.
 */
export const DraftReview = ({
  draft,
  source,
  onRegenerate,
  onConfirm,
  confirming = false,
}: DraftReviewProps) => {
  const [items, setItems] = useState(() => fromDraft(draft));
  // 제목을 고치는 회차. 고치는 동안에는 다른 버튼을 누를 수 없다(LOG-509).
  const [editingKey, setEditingKey] = useState<string>();
  // 직접 내용 수정하기를 연 회차. 열려 있으면 회차 목록 대신 편집 화면을 보인다(3.2.6).
  const [contentKey, setContentKey] = useState<string>();
  const summary = summarize(items);
  // 짧은 자료 안내는 처음 받은 초안으로 정한다. 빼서 1회차가 남은 것과는 다르다.
  const single = draft.sections?.length === 1;
  const busy = editingKey !== undefined || confirming;
  const moveHintId = useId();
  const moreButtons = useRef(new Map<string, HTMLButtonElement>());
  const [announcement, setAnnouncement] = useState('');

  const reorder = useDragReorder({
    onMove: (from, to) => setItems((current) => moveItem(current, from, to)),
    disabled: busy,
  });
  // 끄는 동안에는 위쪽 버튼도 막는다(Figma 3.2.2).
  const locked = busy || reorder.dragging;

  if (contentKey !== undefined) {
    return (
      <ContentEditor
        items={items}
        initialKey={contentKey}
        source={source}
        onSave={(next) => {
          setItems(next);
          setContentKey(undefined);
        }}
        onCancel={() => setContentKey(undefined)}
      />
    );
  }

  // 키보드로 순서를 바꾸는 길. Figma에 없는 메뉴 항목 대신 ⋯ 버튼에서 Alt+위·아래 화살표를 받는다.
  const moveByKeyboard = (key: string, from: number, to: number) => {
    if (to < 0 || to >= items.length) return;
    // 목록 순서가 바뀌며 포커스를 잃을 수 있어, 바로 그린 뒤 같은 회차의 ⋯ 버튼에 포커스를 둔다.
    flushSync(() => setItems((current) => moveItem(current, from, to)));
    moreButtons.current.get(key)?.focus();
    setAnnouncement(`${to + 1}회차로 옮겼어요`);
  };

  const openContentEditor = (key: string) => {
    setContentKey(key);
    window.scrollTo({ top: 0 });
  };

  return (
    <>
      <SplitHeading
        title={single ? '자료가 짧아 1회차로 만들었어요' : '회차를 확인하고 조정해 주세요'}
        description={
          single
            ? '나누고 싶으면 ⋯의 직접 내용 수정하기에서 문단 사이를 나눌 수 있어요.'
            : '카드를 끌어 순서를 바꾸고, 제목을 눌러 수정할 수 있어요. ⋯에서 합치기·나누기·빼기를 해요.'
        }
        source={source}
        actions={
          <>
            <Button variant="secondary" disabled={!onRegenerate || locked} onClick={onRegenerate}>
              전체 다시 나누기
            </Button>
            <Button
              disabled={!onConfirm || editingKey !== undefined || reorder.dragging}
              loading={confirming}
              onClick={() => onConfirm?.(items)}
            >
              이대로 시작하기
            </Button>
          </>
        }
      />
      <SplitSummary {...summary} />
      <p id={moveHintId} hidden>
        Alt와 위아래 화살표로 회차 순서를 바꿀 수 있어요.
      </p>
      <p aria-live="polite" className="sr-only">
        {announcement}
      </p>
      <ol ref={reorder.listRef} aria-label="회차 목록" className="flex flex-col gap-2">
        {items.map((item, index) => {
          const order = index + 1;
          const startEditing = () => setEditingKey(item.key);
          const askRemove = () => {
            // 필사할 회차가 하나도 없으면 확정할 수 없다(Figma 3.2.9).
            if (items.length === 1) {
              toast({ message: '필사할 회차를 하나 이상 남겨주세요.', warning: true });
              return;
            }
            void dialog({
              icon: (
                <span className="flex size-14 items-center justify-center rounded-full bg-error-light">
                  <Icon src={iconTrash} className="text-error" />
                </span>
              ),
              title: `‘${order}회차 · ${displayTitle(item, index)}’${objectParticle(displayTitle(item, index))} 뺄까요?`,
              description: (
                <>
                  뺀 회차는 학습 목록에 나오지 않아요.
                  <br />뒤 회차 번호는 하나씩 앞당겨져요.
                </>
              ),
              cancelLabel: '취소',
              confirmLabel: '빼기',
              destructive: true,
              onConfirm: () => setItems((current) => removeItem(current, item.key)),
            });
          };
          return (
            <li
              key={item.key}
              {...reorder.itemProps(index)}
              className={cn(
                'rounded-28',
                !busy && 'cursor-grab',
                reorder.dragging &&
                  'transition-transform duration-200 select-none motion-reduce:transition-none',
                'data-dragging:relative data-dragging:z-10 data-dragging:cursor-grabbing data-dragging:shadow-drag data-dragging:transition-none',
              )}
            >
              <SectionCard
                order={order}
                title={displayTitle(item, index)}
                keywords={item.keywords}
                charCount={item.charCount}
                estimatedMinutes={item.estimatedMinutes}
                onTitleClick={locked ? undefined : startEditing}
                editingTitle={
                  editingKey === item.key
                    ? {
                        initialTitle: item.title,
                        onSubmit: (title) => {
                          setItems((current) => renameItem(current, item.key, title));
                          setEditingKey(undefined);
                        },
                        onCancel: () => setEditingKey(undefined),
                      }
                    : undefined
                }
                actions={
                  <DropdownMenu
                    label={`${order}회차 더보기`}
                    items={[
                      { label: '제목 수정', icon: iconPencil, onSelect: startEditing },
                      {
                        label: '직접 내용 수정하기',
                        icon: iconScissors,
                        onSelect: () => openContentEditor(item.key),
                      },
                      {
                        label: '이 회차 빼기',
                        icon: iconTrash,
                        onSelect: askRemove,
                        destructive: true,
                        dividerBefore: true,
                      },
                    ]}
                    renderTrigger={(trigger) => (
                      <MoreButton
                        {...trigger}
                        ref={(element) => {
                          if (element) moreButtons.current.set(item.key, element);
                          else moreButtons.current.delete(item.key);
                        }}
                        aria-label={`${order}회차 더보기`}
                        aria-describedby={moveHintId}
                        aria-keyshortcuts="Alt+ArrowUp Alt+ArrowDown"
                        disabled={locked}
                        onKeyDown={(event) => {
                          const step = moveStep(event);
                          if (step === 0) {
                            trigger.onKeyDown(event);
                            return;
                          }
                          event.preventDefault();
                          moveByKeyboard(item.key, index, index + step);
                        }}
                      />
                    )}
                  />
                }
              />
            </li>
          );
        })}
      </ol>
    </>
  );
};
