/**
 * 텍스트 붙여넣기 입력 칸. Figma "텍스트 입력"(2.1.2), placeholder는 위키 2.1.2.
 * TODO(#103): 글자 수, 자료 이름, 긴 글 최대 높이.
 */
export const PasteTextField = () => (
  <textarea
    aria-label="붙여넣을 내용"
    placeholder="외울 내용을 붙여넣으세요"
    className="block h-80 w-full resize-none rounded-20 border border-default bg-default p-6 text-caption-16 font-semibold text-primary outline-none placeholder:text-tertiary focus:border-brand"
  />
);
