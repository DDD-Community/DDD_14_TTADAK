import { Link } from '@tanstack/react-router';
import { useState } from 'react';

import {
  FileCheckAlert,
  FileDragOverlay,
  FileDropzone,
  PasteTextField,
  useFileCheck,
  useWindowFileDrop,
} from '@/features/upload';
import { type UploadMethod, UploadMethodTabs } from '@/pages/upload/UploadMethodTabs';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { Button, Header, type HeaderLinkProps, Icon } from '@/shared/ui';

const renderLink = ({ href, children, ...props }: HeaderLinkProps) => (
  <Link to={href} {...props}>
    {children}
  </Link>
);

/**
 * 자료 넣기 화면(위키 2.1, Figma 2.1.1·2.1.2). 1920 기준 가운데 792 폭(Figma 왼쪽 564).
 * TODO(#64): 비로그인이면 로그인 화면으로 보내고, 로그아웃 버튼을 연결한다.
 */
export const UploadPage = () => {
  const [method, setMethod] = useState<UploadMethod>('file');
  const { checking, errors, check } = useFileCheck();
  const failed = errors.length > 0;
  const dragging = useWindowFileDrop({ enabled: method === 'file' && !checking, onDrop: check });

  return (
    <>
      <Header
        loggedIn
        renderLink={renderLink}
        // Figma에서 자료 넣기는 내 자료 탭 아래라 밑줄을 그린다.
        // TODO(#65): 내 자료 경로로 바꾸고, 다른 경로를 가리키는 링크에 aria-current가 붙지 않게 한다.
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
      {/* 좁은 화면에서도 좌우 20을 두려고 792 + 20×2 폭에 안쪽 여백을 준다.
        아래 여백은 1920×1080 모니터의 Chrome 창 높이(약 945)에서 스크롤이 생기지 않게 40으로 둔다. */}
      <main className="mx-auto w-full max-w-[832px] px-5 pt-20 pb-10">
        {/* Figma: 제목 위쪽 160(헤더 80 아래 80), 탭 위쪽 280이라 제목 영역 높이를 120으로 둔다. */}
        <h1 className="h-30 text-heading-48 font-bold text-primary">자료 넣기</h1>
        <UploadMethodTabs
          value={method}
          onValueChange={setMethod}
          className="gap-7"
          tabs={[
            {
              value: 'file',
              label: '파일 올리기',
              panel: (
                <>
                  <FileDropzone checking={checking} error={failed} onSelect={check} />
                  {/* 걸리면 형식·용량 안내 자리에 오류 안내를 둔다(Figma 2.2.2, 영역 아래 16). */}
                  {failed ? (
                    <FileCheckAlert errors={errors} className="mt-4" />
                  ) : (
                    <p className="mt-4 text-caption-14 font-semibold text-tertiary">
                      PDF · DOCX · TXT · MD 파일, 20MB까지
                    </p>
                  )}
                </>
              ),
            },
            { value: 'paste', label: '텍스트 붙여넣기', panel: <PasteTextField /> },
          ]}
        />
        <div className="mt-12 flex justify-end">
          {/* 파일이나 글이 들어오기 전에는 누를 수 없다(위키 2.1). TODO(#102, #103): 입력에 따라 켠다. */}
          <Button disabled className="w-40">
            회차 나누기
          </Button>
        </div>
      </main>
      {dragging && <FileDragOverlay />}
    </>
  );
};
