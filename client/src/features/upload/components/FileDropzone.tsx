import illustUpload from '@/shared/assets/illust-upload.svg';
import { Button } from '@/shared/ui';

/**
 * 파일 올리기 영역의 기본 모양. Figma "자료 넣기/업로드 영역"(2.1.1).
 * 배경은 Figma 값 rgba(255,141,35,0.03), 브랜드색 3%다.
 * TODO(#100): 드래그 앤 드롭·파일 선택·영역 위에 놓기·검사 중 상태.
 */
export const FileDropzone = () => (
  <div className="flex h-100 flex-col items-center justify-center gap-6 rounded-40 border-2 border-dashed border-brand bg-brand/3">
    <img src={illustUpload} alt="" width={80} height={80} className="size-20" />
    <p className="text-body-24 font-bold text-primary">파일을 여기로 드래그하세요</p>
    <Button variant="secondary" className="w-35">
      파일 선택
    </Button>
  </div>
);
