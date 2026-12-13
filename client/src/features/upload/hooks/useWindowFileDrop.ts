import { useEffect, useEffectEvent, useRef, useState } from 'react';

type UseWindowFileDropOptions = {
  /** 끄면 끌기·놓기를 받지 않는다. 파일 탭이 아니거나 검사 중일 때 끈다. */
  enabled: boolean;
  onDrop: (files: File[]) => void;
};

const hasFiles = (event: DragEvent) => event.dataTransfer?.types.includes('Files') ?? false;

/**
 * 창 어디로든 파일을 끌고 오는지 알려 주고, 놓은 파일을 받는다.
 * Figma "영역 위에 놓기"(1234:21834)는 헤더 아래 전체를 덮으므로 영역이 아니라 창에서 듣는다.
 * @returns 파일을 끌고 있는지
 */
export const useWindowFileDrop = ({ enabled, onDrop }: UseWindowFileDropOptions) => {
  const [dragging, setDragging] = useState(false);
  // 자식 요소를 지날 때마다 enter·leave가 짝지어 오므로, 깊이를 세어 0이 될 때만 끝낸다.
  const depth = useRef(0);
  const handleFiles = useEffectEvent(onDrop);

  useEffect(() => {
    if (!enabled) return undefined;

    const reset = () => {
      depth.current = 0;
      setDragging(false);
    };
    const handleDragEnter = (event: DragEvent) => {
      if (!hasFiles(event)) return;
      depth.current += 1;
      setDragging(true);
    };
    const handleDragLeave = (event: DragEvent) => {
      if (!hasFiles(event)) return;
      depth.current = Math.max(0, depth.current - 1);
      if (depth.current === 0) setDragging(false);
    };
    // dragover를 막아야 브라우저가 drop을 보낸다.
    const handleDragOver = (event: DragEvent) => {
      if (hasFiles(event)) event.preventDefault();
    };
    const handleDrop = (event: DragEvent) => {
      if (!hasFiles(event)) return;
      // 막지 않으면 브라우저가 파일을 새 문서로 열어 화면을 떠난다.
      event.preventDefault();
      reset();
      handleFiles(Array.from(event.dataTransfer?.files ?? []));
    };

    window.addEventListener('dragenter', handleDragEnter);
    window.addEventListener('dragleave', handleDragLeave);
    window.addEventListener('dragover', handleDragOver);
    window.addEventListener('drop', handleDrop);
    return () => {
      window.removeEventListener('dragenter', handleDragEnter);
      window.removeEventListener('dragleave', handleDragLeave);
      window.removeEventListener('dragover', handleDragOver);
      window.removeEventListener('drop', handleDrop);
      reset();
    };
  }, [enabled]);

  return enabled && dragging;
};
