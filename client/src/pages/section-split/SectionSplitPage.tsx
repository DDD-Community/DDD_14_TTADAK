import { Link, Navigate, notFound, useParams } from '@tanstack/react-router';

import { SplittingView, useSplitProgress } from '@/features/section-split';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { isApiRequestError } from '@/shared/api/error';
import { Header, type HeaderLinkProps, Icon } from '@/shared/ui';

const renderLink = ({ href, children, ...props }: HeaderLinkProps) => (
  <Link to={href} {...props}>
    {children}
  </Link>
);

/**
 * 회차 나누기 화면(위키 3.1·3.2·3.3). 처리 상태로 보여 줄 화면을 정해,
 * 업로드 뒤에도 내 자료의 처리 중·실패 카드에서도 같은 경로로 들어온다.
 * TODO(#64): 비로그인이면 로그인 화면으로 보내고, 로그아웃 버튼을 연결한다.
 */
export const SectionSplitPage = () => {
  const { materialId } = useParams({ from: '/materials/$materialId/split' });
  const progress = useSplitProgress(materialId);

  if (progress.error) {
    if (isApiRequestError(progress.error) && progress.error.status === 404) throw notFound();
    throw progress.error;
  }

  // TODO(4.1 회차 목록): 경로가 생기면 확정한 자료는 회차 목록으로 보낸다.
  if (progress.phase === 'confirmed') return <Navigate to="/" replace />;

  return (
    <>
      <Header
        loggedIn
        renderLink={renderLink}
        // Figma에서 회차 나누기는 내 자료 탭 아래라 밑줄을 그린다. TODO(#65): 내 자료 경로로 바꾼다.
        tabs={[
          {
            key: 'materials',
            label: '내 자료',
            href: '/',
            icon: <Icon src={iconFolder} className="size-6.25" />,
            active: true,
          },
        ]}
      />
      {/* Figma 본문 폭 1200, 헤더 아래 약 72. 좁은 화면에서도 좌우 20을 둔다. */}
      <main className="mx-auto flex w-full max-w-[1240px] flex-col gap-8 px-5 pt-18 pb-20">
        {(progress.phase === undefined || progress.phase === 'in-progress') && (
          <SplittingView status={progress.status} slow={progress.slow} />
        )}
        {/* TODO(#106): 3.2 회차 확인 */}
        {progress.phase === 'draft' && (
          <h1 className="text-heading-40 font-bold text-primary">회차를 확인하고 조정해 주세요</h1>
        )}
        {/* TODO(#108): 3.3 회차 나누기 실패와 글 뽑기 실패 */}
        {(progress.phase === 'split-failed' || progress.phase === 'extract-failed') && (
          <h1 className="text-heading-40 font-bold text-primary">회차를 나누지 못했어요</h1>
        )}
      </main>
    </>
  );
};
