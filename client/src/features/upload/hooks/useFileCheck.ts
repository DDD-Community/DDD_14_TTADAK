import { useCallback, useEffect, useRef, useState } from 'react';

import {
  checkFiles,
  MAX_BYTES,
  MAX_FILES,
  type FileCheckError,
} from '@/features/upload/lib/checkFiles';
import { sortByName } from '@/features/upload/lib/fileList';

/** 검사 중을 보여 주는 시간. Figma 프로토타입 "검사 중"(1234:21945)이 1.2초 뒤 다음 화면으로 넘어간다. */
export const CHECK_MS = 1200;

const sameFile = (a: File, b: File) => a.name === b.name && a.size === b.size;

/**
 * 고른 파일을 검사하고(checkFiles), 통과한 파일을 이름 자연 정렬(LOG-104)로 쌓는다.
 * 검사 중을 1.2초 보여 준 뒤 결과를 낸다. 쌓인 파일과 합쳐 10개·20MB를 센다.
 * 새 파일을 고르거나 파일을 빼면 이전 오류는 사라진다(위키 2.2.2 "새 파일을 고르면 사라져요").
 * `initialErrors`는 처음에 보일 오류다. 글 뽑기에 실패해 돌아왔을 때 쓴다.
 */
export const useFileCheck = (initialErrors: FileCheckError[] = []) => {
  const [checking, setChecking] = useState(false);
  const [files, setFiles] = useState<File[]>([]);
  const [errors, setErrors] = useState<FileCheckError[]>(initialErrors);
  const timer = useRef<number | undefined>(undefined);
  // 검사 중에 파일을 빼도 끝나는 시점의 목록과 합쳐 세도록 최신 목록을 따로 둔다.
  const filesRef = useRef(files);

  useEffect(() => {
    filesRef.current = files;
  }, [files]);

  useEffect(() => () => window.clearTimeout(timer.current), []);

  const check = useCallback((picked: File[]) => {
    if (picked.length === 0) return;
    setChecking(true);
    setErrors([]);
    window.clearTimeout(timer.current);
    timer.current = window.setTimeout(() => {
      const existing = filesRef.current;
      const result = checkFiles(picked, existing);
      setChecking(false);
      setFiles(sortByName([...existing, ...result.accepted]));
      setErrors(result.errors);
    }, CHECK_MS);
  }, []);

  const remove = useCallback((file: File) => {
    setFiles((current) => current.filter((kept) => kept !== file));
    setErrors([]);
  }, []);

  /**
   * 뺀 파일을 되돌린다(토스트 "되돌리기"). 그사이 10개가 찼거나, 넣으면 20MB를 넘거나,
   * 같은 파일이 있으면 넣지 않는다.
   */
  const restore = useCallback((file: File) => {
    setFiles((current) => {
      const total = current.reduce((sum, kept) => sum + kept.size, 0);
      return current.length >= MAX_FILES ||
        total + file.size > MAX_BYTES ||
        current.some((kept) => sameFile(kept, file))
        ? current
        : sortByName([...current, file]);
    });
  }, []);

  return { checking, files, errors, check, remove, restore };
};
