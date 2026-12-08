import { useId, useState, type ChangeEvent, type ComponentProps } from 'react';

import { cn } from '@/shared/lib/cn';

export type InputSize = 'md' | 'lg';

export type InputProps = Omit<ComponentProps<'input'>, 'size'> & {
  /** 입력 칸 위 이름. 없으면 aria-label을 넘긴다. */
  label?: string;
  /** md: Figma "입력 칸/한 줄"(48) · lg: "계정/닉네임 입력창"(64) */
  size?: InputSize;
  /** 오류 문구. 있으면 오류 상태로 그리고 도움말 대신 보여 준다. */
  error?: string;
  /** 입력 칸 아래 도움말 */
  helperText?: string;
  /** maxLength와 함께 쓰면 n/max를 보여 준다. */
  showCount?: boolean;
};

// 화면의 입력 칸 위 이름: 자료 넣기 "자료 이름"(Caption/16 SemiBold), 시작하기 "닉네임"(Title/20 Bold). 입력 칸과 12px 간격.
const LABEL: Record<InputSize, string> = {
  md: 'text-caption-16 font-semibold',
  lg: 'text-title-20 font-bold',
};

const BOX: Record<InputSize, string> = {
  md: 'h-12 rounded-15 border-default px-4 text-caption-16 font-semibold',
  lg: 'h-16 rounded-20 border-gray-350 px-6 text-title-20 font-medium',
};

const BOX_ERROR: Record<InputSize, string> = {
  // 오류 상태에서도 포커스가 보이게 테두리를 한 겹 더 두껍게 그린다.
  md: 'border-error focus-within:border-error focus-within:ring-1 focus-within:ring-error',
  lg: 'border-error bg-error-light focus-within:border-error focus-within:ring-1 focus-within:ring-error',
};

// lg placeholder는 Figma "계정/닉네임 입력창" 기본 상태의 Caption/18 Bold gray-350이다.
const FIELD: Record<InputSize, string> = {
  md: 'placeholder:text-tertiary',
  lg: 'placeholder:text-caption-18 placeholder:font-bold placeholder:text-gray-350',
};

const COUNT: Record<InputSize, string> = {
  md: 'text-caption-14 font-semibold',
  lg: 'text-caption-16 font-semibold',
};

/** 한 줄 입력 칸. 포커스·오류 상태, 오류 문구, 글자 수(n/max)를 지원한다. */
export const Input = ({
  label,
  size = 'md',
  error,
  helperText,
  showCount = false,
  id,
  className,
  maxLength,
  value,
  defaultValue,
  onChange,
  'aria-describedby': describedBy,
  ...props
}: InputProps) => {
  const fallbackId = useId();
  const inputId = id ?? fallbackId;
  const messageId = `${inputId}-message`;
  const message = error ?? helperText;

  // 제어(value)·비제어(defaultValue) 둘 다 글자 수를 셀 수 있게 비제어일 때만 길이를 따로 둔다.
  const [uncontrolledLength, setUncontrolledLength] = useState(
    () => String(defaultValue ?? '').length,
  );
  const length = value === undefined ? uncontrolledLength : String(value).length;

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    if (value === undefined) setUncontrolledLength(event.target.value.length);
    onChange?.(event);
  };

  return (
    <div className={cn('flex flex-col gap-2', className)}>
      {label && (
        <label htmlFor={inputId} className={cn('mb-1 text-primary', LABEL[size])}>
          {label}
        </label>
      )}
      <div
        className={cn(
          'flex items-center justify-between gap-3 border bg-default transition-colors focus-within:border-brand has-disabled:bg-subtle',
          BOX[size],
          error && BOX_ERROR[size],
        )}
      >
        <input
          id={inputId}
          maxLength={maxLength}
          value={value}
          defaultValue={defaultValue}
          aria-invalid={error ? true : undefined}
          aria-describedby={
            [describedBy, message && messageId].filter(Boolean).join(' ') || undefined
          }
          className={cn(
            'min-w-0 flex-1 bg-transparent text-primary outline-none disabled:text-disabled',
            FIELD[size],
          )}
          onChange={handleChange}
          {...props}
        />
        {showCount && maxLength !== undefined && (
          <span className={cn('shrink-0 text-tertiary tabular-nums', COUNT[size])}>
            {length}/{maxLength}
          </span>
        )}
      </div>
      {message && (
        <p
          id={messageId}
          className={cn('text-caption-14 font-semibold', error ? 'text-error' : 'text-tertiary')}
        >
          {message}
        </p>
      )}
    </div>
  );
};
