import { apiClient } from '@/shared/api/client';

// 서버 학습 API는 계약 초안(PR #167)에만 있고 서버 openapi.yml에 아직 없어 생성 코드가 없다.
// 계약 모양대로 손으로 쓴 호출이다. 서버 PR(#221·#223)이 머지되면 `pnpm api:generate`의 생성 코드로 바꾼다.

export type StudyActivity = 'TYPING' | 'BLANKS' | 'RECALL';

export type StudySentence = {
  sentenceId: number;
  seq: number;
  paragraphSeq: number;
  text: string;
  written: boolean;
};

export type OpenedStudyRecord = {
  studyRecordId: number;
  activity: StudyActivity;
  sectionOrder: number;
  sectionTitle: string;
  lastOpenedSeq: number;
  sentences: StudySentence[];
};

export type StudyProgress = {
  progressPercent: number;
  remainingSentenceCount: number;
  accuracyPercent: number | null;
  resumeSeq: number | null;
};

export type StudyResult = {
  completed: boolean;
  writtenCharCount: number | null;
  progress: StudyProgress;
};

export type CellCount = { sentenceId: number; cellCount: number };

/** 따라 쓰기 화면 열기. 진행 중인 판을 돌려주거나 새 판을 시작한다 */
export const openStudyRecord = (sectionId: number, signal?: AbortSignal) =>
  apiClient<OpenedStudyRecord>({
    url: `/sections/${sectionId}/study-records`,
    method: 'POST',
    data: { activity: 'TYPING' },
    signal,
  });

/** 칸 수 남기기. 화면 열기 응답을 받을 때마다 부른다. 이미 남긴 판이면 서버가 처음 값을 둔다 */
export const recordCellCounts = (
  studyRecordId: number,
  cellCounts: CellCount[],
  signal?: AbortSignal,
) =>
  apiClient<StudyResult>({
    url: `/study-records/${studyRecordId}/cell-counts`,
    method: 'PUT',
    data: { cellCounts },
    signal,
  });

/** 이어 하기 위치 저장(LOG-906). `lastOpenedSeq`는 1 이상이다 */
export const updateLastOpenedSeq = (studyRecordId: number, lastOpenedSeq: number) =>
  apiClient<null>({
    url: `/study-records/${studyRecordId}`,
    method: 'PATCH',
    data: { lastOpenedSeq },
  });
