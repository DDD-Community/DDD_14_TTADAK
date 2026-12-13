export type SectionSplitPageProps = {
  materialId: number;
};

/**
 * 회차 구분 화면(위키 3.1–3.3). 처리 상태에 따라 나누는 중·확인·실패를 보여 준다.
 * TODO(#105): 회차 나누는 중(3.1)과 처리 상태 폴링.
 */
export const SectionSplitPage = ({ materialId }: SectionSplitPageProps) => (
  <main className="mx-auto w-full max-w-[1300px] px-5 pt-20">
    <h1 className="text-heading-40 font-bold text-primary">자료를 회차로 나누는 중이에요</h1>
    <p className="sr-only">자료 번호 {materialId}</p>
  </main>
);
