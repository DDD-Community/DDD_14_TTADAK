import { useState, type ReactNode } from 'react';

import { Button, Input, type ButtonSize, type ButtonVariant } from '@/shared/ui';

// 공통 UI 상태 확인용 임시 페이지. 로컬에서 /?preview=ui 로 연다(#62). 라우터가 들어오면 개발 전용 라우트로 옮긴다.
const VARIANTS: ButtonVariant[] = ['primary', 'secondary', 'outline', 'text', 'destructive'];
const SIZES: ButtonSize[] = ['sm', 'md', 'lg'];

const Section = ({ title, children }: { title: string; children: ReactNode }) => (
  <section className="flex flex-col gap-4">
    <h2 className="text-title-20 font-bold">{title}</h2>
    {children}
  </section>
);

export const UiPreviewPage = () => {
  const [nickname, setNickname] = useState('따닥따닥★!');

  return (
    <main className="mx-auto flex max-w-[1080px] flex-col gap-12 px-5 py-10">
      <h1 className="text-heading-32 font-bold">공통 UI 미리보기</h1>

      <Section title="Button">
        <div className="overflow-x-auto">
          <table className="border-separate border-spacing-3 text-left">
            <thead>
              <tr className="text-caption-14 text-tertiary">
                <th>종류 \ 크기</th>
                {SIZES.map((size) => (
                  <th key={size}>{size}</th>
                ))}
                <th>disabled</th>
                <th>loading</th>
              </tr>
            </thead>
            <tbody>
              {VARIANTS.map((variant) => (
                <tr key={variant}>
                  <th className="text-caption-14 text-secondary">{variant}</th>
                  {SIZES.map((size) => (
                    <td key={size}>
                      <Button variant={variant} size={size}>
                        버튼
                      </Button>
                    </td>
                  ))}
                  <td>
                    <Button variant={variant} disabled>
                      버튼
                    </Button>
                  </td>
                  <td>
                    <Button variant={variant} loading>
                      버튼
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Section>

      <Section title="Input · md (입력 칸/한 줄)">
        <Input
          label="회차 제목"
          placeholder="제목을 입력해 주세요"
          maxLength={30}
          showCount
          defaultValue="선사 시대의 생활"
        />
        <Input
          label="오류"
          maxLength={30}
          showCount
          defaultValue="선사 시대의 생활"
          error="제목을 1자 이상 입력해 주세요"
        />
        <Input label="비활성" defaultValue="고칠 수 없어요" disabled />
      </Section>

      <Section title="Input · lg (계정/닉네임 입력창)">
        <Input
          size="lg"
          label="닉네임"
          placeholder="닉네임을 입력해 주세요"
          maxLength={10}
          showCount
          helperText="한글·영문·숫자로 2~10자까지 쓸 수 있어요"
        />
        <Input
          size="lg"
          label="닉네임 (오류)"
          maxLength={10}
          showCount
          value={nickname}
          onChange={(e) => setNickname(e.target.value)}
          error="특수문자는 쓸 수 없어요"
        />
      </Section>
    </main>
  );
};
