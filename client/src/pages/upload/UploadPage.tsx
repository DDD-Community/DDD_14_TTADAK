import { useNavigate, useRouterState } from '@tanstack/react-router';
import { useState } from 'react';

import {
  checkPasteText,
  defaultMaterialName,
  defaultPasteName,
  extractFailureError,
  fileTypeLabel,
  FileCheckAlert,
  FileDragOverlay,
  FileDropzone,
  FileList,
  MAX_NAME_LENGTH,
  PasteTextField,
  UploadBottomBar,
  uploadErrorMessage,
  useFileCheck,
  useScrolledOrFits,
  useUploadMaterialMutation,
  useWindowFileDrop,
} from '@/features/upload';
import { AppHeader } from '@/pages/app-header/AppHeader';
import type { SplitEntry } from '@/pages/section-split/splitEntry';
import type { UploadFailure } from '@/pages/upload/uploadFailure';
import { type UploadMethod, UploadMethodTabs } from '@/pages/upload/UploadMethodTabs';
import { countChars } from '@/shared/lib/charCount';
import { cn } from '@/shared/lib/cn';
import { Button, Input, toast } from '@/shared/ui';

/**
 * 자료 넣기 화면(위키 2.1·2.2, Figma 2.1.1·2.1.2·2.2.1·2.2.2). 1920 기준 가운데 792 폭(Figma 왼쪽 564).
 * TODO(#64): 비로그인이면 로그인 화면으로 보낸다.
 */
export const UploadPage = () => {
  // 회차 구분 화면에서 글 뽑기에 실패해 돌아왔으면 그 오류를 처음부터 보인다(위키 2.2.2).
  const failure: UploadFailure | undefined = useRouterState({
    select: (state) => state.location.state.uploadFailure,
  });
  const [failureError] = useState(() => extractFailureError(failure?.reason));
  const failedPaste = failure?.pasted === true;
  const [method, setMethod] = useState<UploadMethod>(failedPaste ? 'paste' : 'file');
  const { checking, files, errors, check, remove, restore } = useFileCheck(
    failureError && !failedPaste ? [failureError] : [],
  );
  // 붙여넣은 글이 실패했으면 새 글을 넣기 전까지 붙여넣기 탭에 안내를 둔다.
  const [pasteError, setPasteError] = useState(failedPaste ? failureError : undefined);
  // null이면 기본값을 따른다. 고치지 않았다면 파일을 넣고 뺄 때마다 기본값이 바로 바뀐다(#102).
  const [nameDraft, setNameDraft] = useState<string | null>(null);
  const scrolledOrFits = useScrolledOrFits();
  const failed = errors.length > 0;
  const hasFiles = files.length > 0;
  const materialName = nameDraft ?? defaultMaterialName(files);
  // 목록이 있고 걸린 파일이 없을 때만 하단 바(Figma 2.2.1). 오류가 있으면 본문 끝에 꺼진 버튼을 둔다(Figma 1234:22362).
  const showBottomBar = method === 'file' && hasFiles && !failed;
  // 붙여넣기 탭은 파일 탭과 입력·자료 이름을 따로 둔다. 탭을 바꿔도 각자 남는다(UploadMethodTabs).
  const [pasteText, setPasteText] = useState('');
  const [pasteNameDraft, setPasteNameDraft] = useState<string | null>(null);
  const pasteCheck = checkPasteText(pasteText);
  const hasPasteText = pasteCheck !== 'empty';
  const pasteName = pasteNameDraft ?? defaultPasteName(pasteText);
  const canSplitPaste = pasteCheck === 'ok' && pasteName.trim() !== '';
  const dragging = useWindowFileDrop({ enabled: method === 'file' && !checking, onDrop: check });

  const handleRemove = (file: File) => {
    remove(file);
    if (files.length === 1) setNameDraft(null);
    // Figma 2.2.1 파일 뺌(1234:22310)의 안내·되돌리기 토스트
    toast({
      message: `${file.name}를 뺐어요`,
      action: { label: '되돌리기', onClick: () => restore(file) },
    });
  };

  const navigate = useNavigate();
  const upload = useUploadMaterialMutation();
  const uploading = upload.isPending;

  // 받으면 바로 202라 회차 나누는 중(3.1)으로 넘어가 처리 상태를 조회한다. 실패하면 입력을 그대로 두고 다시 누르게 한다.
  const submit = () => {
    if (uploading) return;
    const data =
      method === 'file'
        ? { title: materialName.trim(), inputType: 'FILE' as const, files }
        : { title: pasteName.trim(), inputType: 'TEXT' as const, text: pasteText };
    const [first] = files;
    const splitEntry: SplitEntry =
      method === 'file' && first
        ? {
            source: {
              badge: fileTypeLabel(first),
              label: files.length === 1 ? first.name : `${first.name} 외 ${files.length - 1}개`,
            },
          }
        : { source: { badge: '텍스트', label: data.title }, charCount: countChars(pasteText) };
    upload.mutate(
      { data },
      {
        onSuccess: ({ materialId }) => {
          // 응답에 자료 id가 없으면 갈 곳이 없다. 아무 일 없던 것처럼 두지 않고 실패로 알린다.
          if (materialId === undefined) {
            toast({ message: uploadErrorMessage(undefined), warning: true });
            return;
          }
          void navigate({
            to: '/materials/$materialId/split',
            params: { materialId },
            state: { splitEntry },
          });
        },
        onError: (error) => toast({ message: uploadErrorMessage(error), warning: true }),
      },
    );
  };

  const handlePasteChange = (text: string) => {
    setPasteText(text);
    setPasteError(undefined);
    // 글을 모두 지우면 고친 이름도 버리고, 다음에 붙여넣은 글의 첫 줄을 다시 기본값으로 쓴다.
    if (checkPasteText(text) === 'empty') setPasteNameDraft(null);
  };

  return (
    <>
      <AppHeader />
      {/* 좁은 화면에서도 좌우 20을 두려고 792 + 20×2 폭에 안쪽 여백을 준다.
        아래 여백은 1920×1080 모니터의 Chrome 창 높이(약 945)에서 스크롤이 생기지 않게 40으로 둔다. */}
      {/* 하단 바가 있으면 자료 이름 아래 80을 두고 바 높이 96만큼 더 띄운다(Figma 2.2.1). */}
      <main
        className={cn('mx-auto w-full max-w-[832px] px-5 pt-20', showBottomBar ? 'pb-44' : 'pb-10')}
      >
        {/* Figma: 제목 위쪽 160(헤더 80 아래 80), 탭 위쪽 280이라 제목 영역 높이를 120으로 둔다. */}
        <h1 className="h-30 text-heading-48 font-bold text-primary">자료 넣기</h1>
        <UploadMethodTabs
          value={method}
          onValueChange={setMethod}
          className="gap-7"
          tabs={[
            {
              value: 'file',
              label: '파일 올리기',
              panel: hasFiles ? (
                <>
                  {/* 목록이 있으면 오류 안내를 목록 위에 둔다(Figma 1234:22362, 목록 머리와 8). */}
                  {failed && <FileCheckAlert errors={errors} className="mb-2" />}
                  <FileList
                    files={files}
                    checking={checking}
                    onAdd={check}
                    onRemove={handleRemove}
                  />
                  <Input
                    label="자료 이름"
                    value={materialName}
                    maxLength={MAX_NAME_LENGTH}
                    showCount
                    className="mt-10"
                    onChange={(event) => setNameDraft(event.target.value)}
                  />
                </>
              ) : (
                <>
                  <FileDropzone checking={checking} error={failed} onSelect={check} />
                  {/* 걸리면 형식·용량 안내 자리에 오류 안내를 둔다(Figma 2.2.2, 영역 아래 16). */}
                  {failed ? (
                    <FileCheckAlert errors={errors} className="mt-4" />
                  ) : (
                    <p className="mt-4 text-caption-14 font-semibold text-tertiary">
                      PDF · DOCX · TXT · MD 파일, 20MB까지
                    </p>
                  )}
                </>
              ),
            },
            {
              value: 'paste',
              label: '텍스트 붙여넣기',
              panel: (
                <>
                  <PasteTextField value={pasteText} onChange={handlePasteChange} />
                  {pasteError && <FileCheckAlert errors={[pasteError]} className="mt-4" />}
                  {/* 글이 들어오면 칸 아래 32에 자료 이름(Figma 2.1.2 1234:21872). */}
                  {hasPasteText && (
                    <Input
                      label="자료 이름"
                      value={pasteName}
                      maxLength={MAX_NAME_LENGTH}
                      showCount
                      className="mt-8"
                      onChange={(event) => setPasteNameDraft(event.target.value)}
                    />
                  )}
                </>
              ),
            },
          ]}
        />
        {!showBottomBar && (
          // 파일이나 글이 들어오기 전과 오류 상태에서는 누를 수 없다(위키 2.1·2.2.2).
          // 자료 이름이 있으면 그 아래 44(Figma 1234:22362, 2.1.2 1234:21875).
          <div
            className={cn(
              'flex justify-end',
              (method === 'file' ? hasFiles : hasPasteText) ? 'mt-11' : 'mt-12',
            )}
          >
            <Button
              disabled={method === 'file' || !canSplitPaste}
              loading={uploading}
              className="w-40"
              onClick={submit}
            >
              회차 나누기
            </Button>
          </div>
        )}
      </main>
      {showBottomBar && (
        <UploadBottomBar
          visible={scrolledOrFits}
          message={`파일 ${files.length}개를 넣었어요`}
          action={
            <Button
              disabled={checking || materialName.trim() === ''}
              loading={uploading}
              onClick={submit}
            >
              회차 나누기
            </Button>
          }
        />
      )}
      {dragging && <FileDragOverlay />}
    </>
  );
};
