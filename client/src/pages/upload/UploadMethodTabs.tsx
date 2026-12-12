import { type KeyboardEvent, type ReactNode, useId, useRef, useState } from 'react';

import { cn } from '@/shared/lib/cn';

export type UploadMethod = 'file' | 'paste';

type UploadMethodTab = {
  value: UploadMethod;
  label: string;
  panel: ReactNode;
};

export type UploadMethodTabsProps = {
  tabs: UploadMethodTab[];
  /** 처음 선택할 탭. 위키 2.1.1: 진입 시 파일이 선택된 상태 */
  defaultValue?: UploadMethod;
  /** 선택한 탭을 밖에서 정할 때. 주면 onValueChange로 바꾼다. */
  value?: UploadMethod;
  onValueChange?: (value: UploadMethod) => void;
  /** 탭 줄과 패널 사이 간격 등 */
  className?: string;
};

/**
 * 자료 넣는 방법 탭. Figma "자료 넣기/방법 탭"(730:2586), 위키 `Segmented Tab`.
 * 탭을 바꿔도 각 탭의 입력이 남도록 패널을 지우지 않고 숨긴다.
 * 키보드는 WAI-ARIA tabs 패턴(자동 선택)을 따른다: ←→로 옮기며 고르고, Home·End로 처음·끝.
 */
export const UploadMethodTabs = ({
  tabs,
  defaultValue = 'file',
  value,
  onValueChange,
  className,
}: UploadMethodTabsProps) => {
  const [uncontrolled, setUncontrolled] = useState<UploadMethod>(defaultValue);
  const selected = value ?? uncontrolled;
  const setSelected = (next: UploadMethod) => {
    setUncontrolled(next);
    onValueChange?.(next);
  };
  const tabRefs = useRef(new Map<UploadMethod, HTMLButtonElement>());
  const baseId = useId();

  const select = (index: number) => {
    const next = tabs[(index + tabs.length) % tabs.length];
    if (!next) return;
    setSelected(next.value);
    tabRefs.current.get(next.value)?.focus();
  };

  const handleKeyDown = (event: KeyboardEvent<HTMLButtonElement>, index: number) => {
    const target = {
      ArrowRight: index + 1,
      ArrowLeft: index - 1,
      Home: 0,
      End: tabs.length - 1,
    }[event.key];
    if (target === undefined) return;
    event.preventDefault();
    select(target);
  };

  return (
    <div className={cn('flex flex-col', className)}>
      <div
        role="tablist"
        aria-label="자료 넣는 방법"
        className="flex gap-1 self-start rounded-15 bg-subtle p-1"
      >
        {tabs.map((tab, index) => {
          const isSelected = tab.value === selected;
          return (
            <button
              key={tab.value}
              ref={(node) => {
                if (node) tabRefs.current.set(tab.value, node);
                else tabRefs.current.delete(tab.value);
              }}
              type="button"
              role="tab"
              id={`${baseId}-tab-${tab.value}`}
              aria-selected={isSelected}
              aria-controls={`${baseId}-panel-${tab.value}`}
              tabIndex={isSelected ? 0 : -1}
              className={cn(
                'flex h-11 w-45 cursor-pointer items-center justify-center rounded-12 border text-caption-16 font-semibold outline-none focus-visible:ring-3 focus-visible:ring-accent',
                isSelected
                  ? 'border-default bg-default text-primary'
                  : 'border-transparent text-tertiary',
              )}
              onClick={() => setSelected(tab.value)}
              onKeyDown={(event) => handleKeyDown(event, index)}
            >
              {tab.label}
            </button>
          );
        })}
      </div>

      {tabs.map((tab) => (
        <div
          key={tab.value}
          role="tabpanel"
          id={`${baseId}-panel-${tab.value}`}
          aria-labelledby={`${baseId}-tab-${tab.value}`}
          hidden={tab.value !== selected}
        >
          {tab.panel}
        </div>
      ))}
    </div>
  );
};
