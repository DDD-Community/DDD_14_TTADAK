/** 자료 이름 최대 길이. API(`UpdateMaterialBody.title`)와 같다. */
export const MATERIAL_TITLE_MAX_LENGTH = 30;

/** 자료 이름 오류 문구. 문제가 없으면 null. 앞뒤 공백을 뺀 값으로 검사한다. */
export const validateMaterialTitle = (value: string): string | null => {
  const title = value.trim();
  if (title.length === 0) return '이름을 입력해 주세요';
  if (title.length > MATERIAL_TITLE_MAX_LENGTH)
    return `${MATERIAL_TITLE_MAX_LENGTH}자까지 쓸 수 있어요`;
  return null;
};
