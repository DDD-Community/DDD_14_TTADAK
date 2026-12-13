import { type ChangeEvent, useRef } from 'react';

import { MAX_FILES } from '@/features/upload/lib/checkFiles';
import { fileTypeLabel, formatFileSize } from '@/features/upload/lib/fileList';
import iconPlus from '@/shared/assets/icon-plus.svg';
import iconTrash from '@/shared/assets/icon-trash.svg';
import { cn } from '@/shared/lib/cn';
import { Button, Icon } from '@/shared/ui';

/** 선택 창에 보일 형식. FileDropzone과 같다. */
const ACCEPT = '.pdf,.docx,.txt,.md';

export type FileListProps = {
  /** 화면에 보일 순서(이름 자연 정렬)로 받는다. */
  files: File[];
  onRemove: (file: File) => void;
  /** "파일 더 넣기"로 고른 파일 */
  onAdd: (files: File[]) => void;
  /** 더 넣은 파일을 검사하는 중. Figma에 상태가 없어 "파일 더 넣기" 버튼의 loading으로 보여 준다. */
  checking?: boolean;
  className?: string;
};

/**
 * 넣은 파일 목록. Figma 2.2.1(1234:21876): 머리 줄 아래 12, 카드 사이 12, 카드 아래 12에 "파일 더 넣기".
 * 10개가 차면 "파일 더 넣기"를 끄고 아래 8에 안내를 둔다(Figma 1234:22216).
 */
export const FileList = ({
  files,
  onRemove,
  onAdd,
  checking = false,
  className,
}: FileListProps) => {
  const inputRef = useRef<HTMLInputElement>(null);
  const full = files.length >= MAX_FILES;

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    const picked = Array.from(event.target.files ?? []);
    // 같은 파일을 다시 골라도 change가 오도록 비운다.
    event.target.value = '';
    if (picked.length > 0) onAdd(picked);
  };

  return (
    <section aria-labelledby="file-list-title" className={cn('flex flex-col', className)}>
      <div className="flex items-center justify-between">
        <h2 id="file-list-title" className="text-caption-16 font-semibold text-primary">
          넣은 파일 {files.length}개
        </h2>
        <p className="text-caption-14 font-semibold text-secondary">
          {files.length} / {MAX_FILES}
        </p>
      </div>
      <ul className="mt-3 flex flex-col gap-3">
        {files.map((file) => (
          <FileCard key={`${file.name}-${file.size}`} file={file} onRemove={onRemove} />
        ))}
      </ul>
      <Button
        variant="outline"
        icon={<Icon src={iconPlus} className="size-4" />}
        disabled={full}
        loading={checking}
        className="mt-3 w-full"
        onClick={() => inputRef.current?.click()}
      >
        파일 더 넣기
      </Button>
      {full && (
        <p className="mt-2 text-caption-14 font-semibold text-secondary">
          파일은 최대 {MAX_FILES}개까지 넣을 수 있어요
        </p>
      )}
      <input
        ref={inputRef}
        type="file"
        multiple
        accept={ACCEPT}
        aria-label="더 넣을 파일"
        className="hidden"
        onChange={handleChange}
      />
    </section>
  );
};

/** Figma "파일 카드": 높이 80, 테두리 1, 라운드 20, 좌우 24, 사이 16. 형식 표시 48, 빼기 버튼 40. */
const FileCard = ({ file, onRemove }: { file: File; onRemove: (file: File) => void }) => (
  <li className="flex h-20 items-center gap-4 rounded-20 border border-default bg-default px-6">
    <span className="flex size-12 shrink-0 items-center justify-center rounded-12 bg-accent-light text-caption-12 font-semibold text-accent">
      {fileTypeLabel(file)}
    </span>
    <div className="flex min-w-0 flex-1 flex-col gap-0.5">
      {/* 긴 이름은 한 줄에서 말줄임하고, 전체 이름은 title로 보여 준다. */}
      <p title={file.name} className="truncate text-title-20 font-bold text-primary">
        {file.name}
      </p>
      <p className="text-caption-14 font-semibold text-secondary">{formatFileSize(file.size)}</p>
    </div>
    <button
      type="button"
      aria-label={`${file.name} 빼기`}
      className="flex size-10 shrink-0 cursor-pointer items-center justify-center rounded-12 text-primary outline-none focus-visible:ring-3 focus-visible:ring-accent"
      onClick={() => onRemove(file)}
    >
      <Icon src={iconTrash} className="size-4.5" />
    </button>
  </li>
);
