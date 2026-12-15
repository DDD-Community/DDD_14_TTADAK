import { http, HttpResponse } from 'msw';

import type { OpenedStudyRecord, StudyResult } from '@/features/transcription/api/studyRecord';

// 테스트용 MSW 핸들러. 생성 코드의 핸들러처럼 서버 봉투로 응답한다.
// 서버 PR 머지 뒤에는 생성된 `*.msw.ts`로 바꾼다.

const envelope = (data: unknown) => HttpResponse.json({ result: 'SUCCESS', data, error: null });

export const openStudyRecordHandler = (data: OpenedStudyRecord) =>
  http.post('*/sections/:sectionId/study-records', () => envelope(data));

export const recordCellCountsHandler = (data: StudyResult) =>
  http.put('*/study-records/:studyRecordId/cell-counts', () => envelope(data));

export const updateLastOpenedSeqHandler = () =>
  http.patch('*/study-records/:studyRecordId', () => envelope(null));

export const studyResult = (overrides: Partial<StudyResult['progress']> = {}): StudyResult => ({
  completed: false,
  writtenCharCount: null,
  progress: {
    progressPercent: 0,
    remainingSentenceCount: 0,
    accuracyPercent: null,
    resumeSeq: null,
    ...overrides,
  },
});
