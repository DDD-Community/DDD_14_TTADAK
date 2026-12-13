import { type ChangeEvent, useEffect, useRef, useState } from 'react';

import illustUpload from '@/shared/assets/illust-upload.svg';
import illustUploadError from '@/shared/assets/illust-upload-error.svg';
import { cn } from '@/shared/lib/cn';
import { Button, LoadingIndicator, ProgressBar } from '@/shared/ui';

/** 선택 창에 보일 형식(위키 2.1.1 "PDF·DOCX·TXT·MD 파일만 보여요"). 실제 검사는 #101에서 한다. */
const ACCEPT = '.pdf,.docx,.txt,.md';

export type FileDropzoneProps = {
  /** 고른 파일. 선택 창을 닫기만 하면 부르지 않는다. */
  onSelect: (files: File[]) => void;
  /** Figma 상태 "검사 중"(730:2377) */
  checking?: boolean;
  /** Figma 상태 "error"(2.2.2 1234:21935). 테두리를 빨간 실선으로 바꾸고 다른 파일은 그대로 받는다. */
  error?: boolean;
};

/**
 * 파일 올리기 영역. Figma 컴포넌트 "자료 넣기/업로드 영역"(730:2184).
 * 영역 아무 곳을 눌러도 선택 창이 열리고(Figma 영역 클릭), 키보드는 "파일 선택" 버튼으로 연다.
 * 끌어다 놓기는 창 전체에서 받는다(useWindowFileDrop, FileDragOverlay).
 * 배경은 Figma 값 rgba(255,141,35,0.03), 브랜드색 3%다. error 상태는 #FFEBEB 14%, 테두리 1px #E5484D다.
 */
export const FileDropzone = ({ onSelect, checking = false, error = false }: FileDropzoneProps) => {
  const inputRef = useRef<HTMLInputElement>(null);

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(event.target.files ?? []);
    // 같은 파일을 다시 골라도 change가 오도록 비운다.
    event.target.value = '';
    if (files.length > 0) onSelect(files);
  };

  return (
    <>
      {/* 버튼의 클릭도 이 영역으로 올라와 한 번만 연다. 키보드 사용자는 버튼으로 같은 동작을 한다. */}
      <div
        aria-busy={checking}
        className={cn(
          'flex h-100 flex-col items-center justify-center gap-6 rounded-40',
          !checking && 'cursor-pointer',
          error && !checking
            ? 'border border-error bg-error-light/14'
            : cn('border-2 border-brand bg-brand/3', checking ? 'border-solid' : 'border-dashed'),
        )}
        onClick={checking ? undefined : () => inputRef.current?.click()}
      >
        {checking ? (
          <CheckingContent />
        ) : (
          <>
            <img
              src={error ? illustUploadError : illustUpload}
              alt=""
              width={80}
              height={80}
              className="size-20"
            />
            {/* Figma 오류 상태(730:2578)는 문구가 "여기로 드래그하세요"로 짧다. */}
            <p className="text-body-24 font-bold text-primary">
              {error ? '여기로 드래그하세요' : '파일을 여기로 드래그하세요'}
            </p>
            <Button variant="secondary" className="w-35">
              파일 선택
            </Button>
          </>
        )}
      </div>
      {/* input의 클릭이 영역으로 올라가 다시 열지 않도록 영역 밖에 둔다. */}
      <input
        ref={inputRef}
        type="file"
        multiple
        accept={ACCEPT}
        aria-label="올릴 파일"
        className="hidden"
        onChange={handleChange}
      />
    </>
  );
};

/** 진행 막대가 차기 시작하는 시각과 채우는 시간. Figma "진행 막대 채움"(681:381) 프로토타입 0.04초 뒤 0.92초 ease-out. */
const FILL_DELAY_MS = 40;

// 검사 중 문구에는 파일 이름을 쓰지 않는다. 여러 개를 올릴 때 한 파일만 올라가는 것처럼 읽힌다(위키 2.1.1, 12/06 PM 결정).
const CheckingContent = () => {
  const [filled, setFilled] = useState(false);

  useEffect(() => {
    const id = window.setTimeout(() => setFilled(true), FILL_DELAY_MS);
    return () => window.clearTimeout(id);
  }, []);

  return (
    <>
      <LoadingIndicator label="파일을 확인하는 중" />
      <div className="flex flex-col items-center gap-1">
        {/* 로딩 인디케이터(role=status)가 같은 말을 읽어 주므로 두 번 읽히지 않게 숨긴다. */}
        <p aria-hidden className="text-body-24 font-bold text-primary">
          파일을 확인하는 중
        </p>
        <p className="text-caption-14 font-semibold text-tertiary">형식과 용량을 확인하고 있어요</p>
      </div>
      <ProgressBar
        value={filled ? 100 : 0}
        label="파일 확인 진행"
        className="w-80 [&>div]:duration-[920ms] [&>div]:ease-out"
      />
    </>
  );
};
