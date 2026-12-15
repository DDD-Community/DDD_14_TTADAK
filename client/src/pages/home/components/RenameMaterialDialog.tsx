import { useState } from 'react';

import { MATERIAL_TITLE_MAX_LENGTH, validateMaterialTitle } from '@/features/material';
import { isApiRequestError } from '@/shared/api/error';
import { Dialog, Input } from '@/shared/ui';

export type RenameMaterialDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  /** 지금 이름. 입력 칸을 이 값으로 채운다. */
  currentTitle: string;
  /** 앞뒤 공백을 뺀 새 이름으로 부른다. reject하면 창을 열어 두고 오류를 보인다. */
  onSubmit: (title: string) => Promise<unknown>;
};

/** 자료 이름 바꾸기 창. 열 때마다 새로 그려 입력 값을 지금 이름으로 되돌린다(부모가 key를 바꾼다). */
export const RenameMaterialDialog = ({
  open,
  onOpenChange,
  currentTitle,
  onSubmit,
}: RenameMaterialDialogProps) => {
  const [value, setValue] = useState(currentTitle);
  const [error, setError] = useState<string>();
  const [submitting, setSubmitting] = useState(false);

  const unchanged = value.trim() === currentTitle;

  const submit = async () => {
    if (submitting || unchanged) return;
    const invalid = validateMaterialTitle(value);
    if (invalid) {
      setError(invalid);
      return;
    }
    setSubmitting(true);
    try {
      await onSubmit(value.trim());
      onOpenChange(false);
    } catch (caught) {
      setError(isApiRequestError(caught) ? caught.message : '이름을 바꾸지 못했어요');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Dialog
      open={open}
      onOpenChange={onOpenChange}
      title="자료 이름 바꾸기"
      confirmLabel="저장"
      onConfirm={() => void submit()}
      confirmLoading={submitting}
      confirmDisabled={unchanged}
    >
      {/* Enter로도 저장한다. 확인 버튼은 Dialog 아래에 있어 form 밖이다. */}
      <form
        noValidate
        onSubmit={(event) => {
          event.preventDefault();
          void submit();
        }}
      >
        <Input
          aria-label="자료 이름"
          value={value}
          onChange={(event) => {
            setValue(event.target.value);
            setError(undefined);
          }}
          maxLength={MATERIAL_TITLE_MAX_LENGTH}
          showCount
          error={error}
          readOnly={submitting}
        />
      </form>
    </Dialog>
  );
};
