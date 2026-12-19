import type { FileCheckError, FileCheckErrorKind } from '@/features/upload/lib/checkFiles';
import iconCircleAlert from '@/shared/assets/icon-circle-alert.svg';
import { cn } from '@/shared/lib/cn';
import { Icon } from '@/shared/ui';

/** 제목은 무엇을 못 했는지, 본문은 어떻게 하면 되는지. 위키 policy/files "오류 문구"(s4-1)와 같다. */
const MESSAGES: Record<FileCheckErrorKind, { title: string; body: string }> = {
  format: {
    title: '이 형식은 올릴 수 없어요',
    body: 'txt·md·docx 파일과 글자로 된 PDF만 올릴 수 있어요.',
  },
  ppt: { title: 'PPT는 바로 올릴 수 없어요', body: 'PDF로 저장한 뒤 올려 주세요.' },
  hwp: { title: '한글(hwp) 파일은 바로 올릴 수 없어요', body: 'PDF로 저장한 뒤 올려 주세요.' },
  doc: { title: '예전 Word(doc) 파일은 올릴 수 없어요', body: 'docx로 저장한 뒤 올려 주세요.' },
  image: { title: '사진은 아직 올릴 수 없어요', body: '글자로 된 파일을 올려 주세요.' },
  size: { title: '파일이 너무 커요', body: '한 번에 20MB까지 올릴 수 있어요.' },
  empty: { title: '빈 파일이에요', body: '내용이 있는 파일을 올려 주세요.' },
  count: { title: '파일은 10개까지 올릴 수 있어요', body: '나머지는 다른 자료로 올려 주세요.' },
  // 글 뽑기 실패. 위키 policy/extract 2장(s2), 분량은 policy/files 4.1
  scanned: { title: '스캔한 PDF는 아직 올릴 수 없어요', body: '글자로 된 PDF를 올려 주세요.' },
  encrypted: { title: '암호가 걸린 PDF예요', body: '암호를 푼 뒤 다시 올려 주세요.' },
  short: { title: '글이 너무 짧아요', body: '30자 이상인 자료를 올려 주세요.' },
  long: { title: '글이 너무 길어요', body: '한 자료는 10만 자까지예요. 나눠서 올려 주세요.' },
  unreadable: { title: '글자를 읽지 못했어요', body: '파일을 다시 올려 주세요.' },
};

export type FileCheckAlertProps = {
  errors: FileCheckError[];
  className?: string;
};

/**
 * 파일 검사 오류 안내. Figma 2.2.2(1234:21937): #FFEBEB 바탕, 라운드 20, 빨간 느낌표 아이콘.
 * 여러 파일이 걸리면 파일마다 한 줄씩, 제목 앞에 파일 이름을 붙인다(Figma 1234:22362).
 */
export const FileCheckAlert = ({ errors, className }: FileCheckAlertProps) => {
  if (errors.length === 0) return null;

  return (
    <ul
      role="alert"
      className={cn('flex flex-col gap-3 rounded-20 bg-error-light px-5 py-4', className)}
    >
      {errors.map((error, index) => {
        const { title, body } = MESSAGES[error.kind];
        return (
          // 같은 파일 이름이 다른 까닭으로 두 번 나올 수 있어 순서를 키로 쓴다. 목록은 매번 통째로 바뀐다.
          <li key={index} className="flex items-start gap-3">
            {/* 제목 줄 높이 26 가운데에 20 아이콘을 맞춘다. */}
            <Icon src={iconCircleAlert} className="mt-0.75 size-5 text-error" />
            <div className="flex flex-col gap-0.5">
              <p className="text-caption-16 font-semibold text-primary">
                {error.fileName ? `${error.fileName}: ${title}` : title}
              </p>
              <p className="text-caption-14 font-medium text-secondary">{body}</p>
            </div>
          </li>
        );
      })}
    </ul>
  );
};
