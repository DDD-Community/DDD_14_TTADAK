// unwrap-envelope.ts로 스펙에서 봉투를 벗기면 생성된 MSW 핸들러도 봉투 없이 응답한다. 실제 서버와 같도록 다시 감싼다.
import { readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs';
import path from 'node:path';

// HttpResponse.json(<overrideResponse ?? getXResponseMock()>, { status: 2xx
const JSON_SUCCESS =
  /HttpResponse\.json\((overrideResponse !== undefined[^;]*?ResponseMock\(\)),(\s*\{ status: 2\d\d)/g;
// new HttpResponse(null, { status: 2xx   (데이터 없는 성공 응답)
const EMPTY_SUCCESS = /new HttpResponse\(null,(\s*\{ status: 2\d\d)/g;
const HANDLER = /\bhttp\.(?:get|post|put|patch|delete)\b/g;
const ENVELOPE = "HttpResponse.json({ result: 'SUCCESS',";

export const wrapMockEnvelope = (source: string): string => {
  const wrapped = source
    .replace(JSON_SUCCESS, `${ENVELOPE} data: $1, error: null },$2`)
    .replace(EMPTY_SUCCESS, `${ENVELOPE} data: null, error: null },$1`);
  // Orval이 핸들러 모양을 바꾸면 패턴이 어긋나 깨진 mock이 조용히 생긴다. 핸들러 수와 감싼 수를 맞춰 본다.
  const handlers = source.match(HANDLER)?.length ?? 0;
  if (wrapped.split(ENVELOPE).length - 1 !== handlers) {
    throw new Error(
      '봉투로 감싸지 못한 MSW 응답이 있습니다. orval/wrap-mock-envelope.ts의 패턴을 확인하세요.',
    );
  }
  return wrapped;
};

const mockFiles = (dir: string): string[] =>
  readdirSync(dir).flatMap((name) => {
    const p = path.join(dir, name);
    if (statSync(p).isDirectory()) return mockFiles(p);
    return p.endsWith('.msw.ts') ? [p] : [];
  });

export const wrapMockEnvelopeIn = (dir: string) => {
  for (const file of mockFiles(dir)) {
    writeFileSync(file, wrapMockEnvelope(readFileSync(file, 'utf8')));
  }
};
