import { useNavigate } from '@tanstack/react-router';

import { Dialog } from '@/shared/ui';

/**
 * 샘플 나가기 확인(Figma 0.2.2.1.7·0.2.2.2.7·0.2.2.3.6). 문구는 Figma대로 둔다(샘플은 실제로 저장하지 않는다).
 * 샘플은 회차 목록이 없어 [회차 목록으로]는 시작 화면(`/`)으로 간다.
 * [계속 쓰기]·ESC·배경 클릭은 창을 닫고, 닫힌 다음 프레임에 `onResume`을 불러 입력 칸으로 돌아가게 한다.
 */
export const SampleExitDialog = ({
  open,
  onOpenChange,
  onResume,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onResume: () => void;
}) => {
  const navigate = useNavigate();
  const handleOpenChange = (next: boolean) => {
    onOpenChange(next);
    // 창이 닫히면서 포커스를 ✕로 돌려놓으므로, 닫힌 다음 프레임에 옮긴다
    if (!next) requestAnimationFrame(onResume);
  };
  return (
    <Dialog
      open={open}
      onOpenChange={handleOpenChange}
      title="학습을 그만둘까요?"
      description={
        <>
          지금까지 쓴 내용은 저장돼요.
          <br />
          다음에 이 문장부터 이어서 쓸 수 있어요.
        </>
      }
      cancelLabel="회차 목록으로"
      onCancelClick={() => void navigate({ to: '/' })}
      confirmLabel="계속 쓰기"
      onConfirm={() => handleOpenChange(false)}
    />
  );
};
