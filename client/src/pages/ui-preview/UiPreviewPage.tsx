import { useState, type ReactNode } from 'react';

import {
  Button,
  Dialog,
  DropdownMenu,
  dialog as confirmDialog,
  Header,
  Icon,
  Input,
  FileIconCluster,
  LoadingIndicator,
  StateView,
  ProgressBar,
  toast,
  type ButtonSize,
  type ButtonVariant,
} from '@/shared/ui';
import iconFolder from '@/shared/assets/icon-folder.svg';

// 공통 UI 상태 확인용 임시 페이지. 로컬에서 /?preview=ui 로 연다(#62). 라우터가 들어오면 개발 전용 라우트로 옮긴다.
const VARIANTS: ButtonVariant[] = ['primary', 'secondary', 'outline', 'text', 'destructive'];
const SIZES: ButtonSize[] = ['sm', 'md', 'lg'];
const SORTS = ['최근 학습 순', '최근 추가 순', '이름 순'] as const;

const Section = ({ title, children }: { title: string; children: ReactNode }) => (
  <section className="flex flex-col gap-4">
    <h2 className="text-title-20 font-bold">{title}</h2>
    {children}
  </section>
);

export const UiPreviewPage = () => {
  const [nickname, setNickname] = useState('따닥따닥★!');
  const [dialog, setDialog] = useState<'nickname' | null>(null);
  const [sort, setSort] = useState<(typeof SORTS)[number]>('최근 학습 순');
  const [progress, setProgress] = useState(40);

  return (
    <>
      <div className="flex flex-col gap-4 bg-subtle py-4">
        <Header
          loggedIn={false}
          onLoginClick={() => toast({ message: '로그인 버튼을 눌렀어요' })}
        />
        <Header
          loggedIn
          tabs={[
            {
              key: 'materials',
              label: '내 자료',
              href: '/',
              icon: <Icon src={iconFolder} className="size-6.25" />,
              active: true,
            },
          ]}
          onLogoutClick={() => toast({ message: '로그아웃 버튼을 눌렀어요' })}
        />
      </div>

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

        <Section title="Dialog">
          <div className="flex flex-wrap gap-3">
            <Button
              variant="secondary"
              onClick={() =>
                void confirmDialog({
                  title: '로그아웃할까요?',
                  description: '다시 로그인하면 올린 자료와 학습 기록을 그대로 볼 수 있어요.',
                  confirmLabel: '로그아웃',
                })
              }
            >
              일반 확인 창 (dialog())
            </Button>
            <Button
              variant="secondary"
              onClick={() =>
                void confirmDialog({
                  title: '이 회차를 뺄까요?',
                  description: '뺀 회차는 필사 목록에서 사라져요.',
                  confirmLabel: '빼기',
                  destructive: true,
                  onConfirm: () => new Promise((resolve) => setTimeout(resolve, 1200)),
                }).then((ok) => ok && toast({ message: '회차를 뺐어요' }))
              }
            >
              파괴적 확인 창 (async)
            </Button>
            <Button variant="secondary" onClick={() => setDialog('nickname')}>
              입력이 있는 확인 창
            </Button>
          </div>
          <Dialog
            open={dialog === 'nickname'}
            onOpenChange={(open) => setDialog(open ? 'nickname' : null)}
            title="닉네임 변경"
            confirmLabel="저장"
            onConfirm={() => {
              setDialog(null);
              toast({ message: '닉네임을 바꿨어요' });
            }}
          >
            <Input
              aria-label="닉네임"
              defaultValue="따닥이"
              maxLength={10}
              showCount
              helperText="한글·영문·숫자로 2~10자까지 쓸 수 있어요"
            />
          </Dialog>
        </Section>

        <Section title="Toast">
          <div className="flex flex-wrap gap-3">
            <Button variant="secondary" onClick={() => toast({ message: '자료를 삭제했어요.' })}>
              안내
            </Button>
            <Button
              variant="secondary"
              onClick={() =>
                toast({
                  message: '한 번에 하나씩 올릴 수 있어요. 첫 번째 파일만 올렸어요.',
                  warning: true,
                })
              }
            >
              경고
            </Button>
            <Button
              variant="secondary"
              onClick={() =>
                toast({
                  message: '1회차와 2회차를 합쳤어요',
                  action: { label: '되돌리기', onClick: () => toast({ message: '되돌렸어요' }) },
                })
              }
            >
              액션 버튼
            </Button>
          </div>
        </Section>

        <Section title="DropdownMenu">
          <div className="flex flex-wrap items-start gap-10">
            <DropdownMenu
              label="자료 더보기"
              align="start"
              items={[
                { label: '이름 바꾸기', onSelect: () => toast({ message: '이름 바꾸기' }) },
                {
                  label: '삭제',
                  destructive: true,
                  onSelect: () =>
                    void confirmDialog({
                      title: '자료를 지울까요?',
                      confirmLabel: '지우기',
                      destructive: true,
                    }),
                },
              ]}
            />
            <DropdownMenu
              type="radio"
              align="start"
              items={SORTS.map((label) => ({
                label,
                selected: label === sort,
                onSelect: () => setSort(label),
              }))}
              renderTrigger={(props) => (
                <Button variant="text" {...props}>
                  {sort} ▾
                </Button>
              )}
            />
          </div>
        </Section>

        <Section title="StateView · FileIconCluster">
          <div className="flex w-full flex-col">
            <StateView
              icon={<FileIconCluster />}
              title="제목"
              description="설명 한 줄"
              action={<Button size="sm">버튼</Button>}
            />
          </div>
        </Section>

        <Section title="LoadingIndicator · ProgressBar">
          <LoadingIndicator />
          <div className="flex max-w-[320px] flex-col gap-3">
            <ProgressBar label="파일 올리는 중" value={progress} />
            <input
              type="range"
              aria-label="진행 값"
              value={progress}
              onChange={(e) => setProgress(Number(e.target.value))}
            />
          </div>
        </Section>
      </main>
    </>
  );
};
