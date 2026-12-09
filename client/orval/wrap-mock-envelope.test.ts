import { describe, expect, it } from 'vitest';

import { wrapMockEnvelope } from './wrap-mock-envelope.ts';

const handler = (body: string) => `http.get('*/members/me', async (info) => {
    return ${body}
  })`;

describe('wrapMockEnvelope', () => {
  it('데이터가 있는 성공 응답을 봉투로 감싼다', () => {
    const source = handler(`HttpResponse.json(overrideResponse !== undefined
    ? (typeof overrideResponse === "function" ? await overrideResponse(info) : overrideResponse)
    : getGetMyProfileResponseMock(),
      { status: 200
      })`);

    expect(wrapMockEnvelope(source)).toBe(
      handler(`HttpResponse.json({ result: 'SUCCESS', data: overrideResponse !== undefined
    ? (typeof overrideResponse === "function" ? await overrideResponse(info) : overrideResponse)
    : getGetMyProfileResponseMock(), error: null },
      { status: 200
      })`),
    );
  });

  it('데이터가 없는 성공 응답은 data: null 봉투로 바꾼다', () => {
    const source = handler(`new HttpResponse(null,
      { status: 200
      })`);

    expect(wrapMockEnvelope(source)).toBe(
      handler(`HttpResponse.json({ result: 'SUCCESS', data: null, error: null },
      { status: 200
      })`),
    );
  });

  it('감싸지 못한 핸들러가 있으면 생성을 멈춘다', () => {
    const source = handler(`HttpResponse.json(overrideResponse, { status: 200 })`);

    expect(() => wrapMockEnvelope(source)).toThrow('봉투로 감싸지 못한 MSW 응답');
  });
});
