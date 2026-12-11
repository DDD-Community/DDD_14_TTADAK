import { MATERIAL_SORT_OPTIONS } from '@/features/material';
import type { MaterialSort } from '@/shared/api/generated/model';
import iconChevronDown from '@/shared/assets/icon-chevron-down.svg';
import { cn } from '@/shared/lib/cn';
import { DropdownMenu, Icon } from '@/shared/ui';

export type MaterialSortMenuProps = {
  value: MaterialSort;
  onChange: (sort: MaterialSort) => void;
};

/** 내 자료 정렬. 열기 버튼은 지금 정렬 이름과 ⌄, 메뉴는 Figma "정렬 메뉴"(1165:14968). */
export const MaterialSortMenu = ({ value, onChange }: MaterialSortMenuProps) => {
  const current = MATERIAL_SORT_OPTIONS.find((option) => option.value === value);

  return (
    <DropdownMenu
      type="radio"
      align="end"
      items={MATERIAL_SORT_OPTIONS.map((option) => ({
        label: option.label,
        selected: option.value === value,
        onSelect: () => onChange(option.value),
      }))}
      renderTrigger={(props) => (
        <button
          type="button"
          aria-label={`정렬: ${current?.label}`}
          className="inline-flex h-11 cursor-pointer touch-manipulation items-center gap-1.5 rounded-12 px-2 text-caption-16 font-semibold text-secondary outline-none hover:text-primary focus-visible:ring-3 focus-visible:ring-accent"
          {...props}
        >
          {current?.label}
          <Icon
            src={iconChevronDown}
            className={cn(
              'size-5 transition-transform motion-reduce:transition-none',
              props['aria-expanded'] && 'rotate-180',
            )}
          />
        </button>
      )}
    />
  );
};
