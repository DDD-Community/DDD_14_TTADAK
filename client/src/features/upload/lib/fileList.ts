/** 자료 이름 최대 길이(LOG-107, 12/04 디자인 확인) */
export const MAX_NAME_LENGTH = 30;

const MB = 1024 * 1024;

// 숫자를 숫자로 비교해 `2주차`가 `10주차`보다 앞에 온다.
const collator = new Intl.Collator('ko', { numeric: true, sensitivity: 'base' });

/** 파일 이름의 자연 정렬 순서로 새 배열을 만든다(LOG-104). */
export const sortByName = (files: File[]) =>
  [...files].sort((a, b) => collator.compare(a.name, b.name));

const stripExtension = (name: string) => {
  const dot = name.lastIndexOf('.');
  return dot > 0 ? name.slice(0, dot) : name;
};

/**
 * 자료 이름 기본값(LOG-107). 파일 하나면 확장자를 뺀 이름, 여러 개면 "첫 파일 이름 외 n개".
 * 30자를 넘으면 30자에서 자른다. files는 화면에 보이는 순서(자연 정렬)로 받는다.
 */
export const defaultMaterialName = (files: File[]) => {
  const [first] = files;
  if (!first) return '';
  const base = stripExtension(first.name);
  const name = files.length === 1 ? base : `${base} 외 ${files.length - 1}개`;
  return name.slice(0, MAX_NAME_LENGTH);
};

/** 파일 카드의 용량. Figma 2.2.1처럼 MB로 소수 한 자리까지 쓰고, 아주 작아도 0.1MB로 쓴다. */
export const formatFileSize = (bytes: number) => `${Math.max(bytes / MB, 0.1).toFixed(1)}MB`;

/** 파일 카드의 형식 표시. 확장자를 대문자로 쓰고, markdown은 MD로 줄인다. */
export const fileTypeLabel = (file: File) => {
  const dot = file.name.lastIndexOf('.');
  const extension = dot > 0 ? file.name.slice(dot + 1).toUpperCase() : '';
  return extension === 'MARKDOWN' ? 'MD' : extension;
};
