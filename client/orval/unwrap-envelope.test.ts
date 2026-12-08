import { describe, expect, it } from 'vitest';

import { unwrapEnvelope } from './unwrap-envelope.ts';

const envelope = (data: Record<string, unknown>) => ({
  allOf: [{ $ref: '#/components/schemas/ApiResponse' }, { type: 'object', properties: { data } }],
});

const specWith = (responses: Record<string, unknown>) => ({
  paths: { '/members/me': { get: { responses } } },
});

const responsesOf = (spec: ReturnType<typeof specWith>) => spec.paths['/members/me'].get.responses;

describe('unwrapEnvelope', () => {
  it('성공 응답의 봉투를 벗겨 data 스키마만 남긴다', () => {
    const spec = specWith({
      '200': {
        content: {
          'application/json': { schema: envelope({ $ref: '#/components/schemas/MemberProfile' }) },
        },
      },
    });

    unwrapEnvelope(spec);

    expect(responsesOf(spec)['200']).toEqual({
      content: { 'application/json': { schema: { $ref: '#/components/schemas/MemberProfile' } } },
    });
  });

  it('예시에서도 data만 남긴다', () => {
    const body = (data: unknown) => ({ result: 'SUCCESS', data, error: null });
    const spec = specWith({
      '200': {
        content: {
          'application/json': {
            schema: envelope({ $ref: '#/components/schemas/MemberProfile' }),
            example: body({ nickname: '타닥' }),
            examples: { renamed: { summary: '바꾼 뒤', value: body({ nickname: '장작' }) } },
          },
        },
      },
    });

    unwrapEnvelope(spec);

    expect(responsesOf(spec)['200']).toEqual({
      content: {
        'application/json': {
          schema: { $ref: '#/components/schemas/MemberProfile' },
          example: { nickname: '타닥' },
          examples: { renamed: { summary: '바꾼 뒤', value: { nickname: '장작' } } },
        },
      },
    });
  });

  it('data에 타입이 없으면(nullable만 있으면) content를 지워 void 응답으로 만든다', () => {
    const spec = specWith({
      '200': {
        description: '로그아웃 성공',
        content: {
          'application/json': { schema: envelope({ nullable: true, example: null }) },
        },
      },
    });

    unwrapEnvelope(spec);

    expect(responsesOf(spec)['200']).toEqual({ description: '로그아웃 성공' });
  });

  it('오류 응답과 봉투가 아닌 응답은 그대로 둔다', () => {
    const error = {
      content: {
        'application/json': { schema: { $ref: '#/components/schemas/ApiResponse' } },
      },
    };
    const plain = {
      content: { 'application/json': { schema: { type: 'string' } } },
    };
    const spec = specWith({ '201': structuredClone(plain), '401': structuredClone(error) });

    unwrapEnvelope(spec);

    expect(responsesOf(spec)['201']).toEqual(plain);
    expect(responsesOf(spec)['401']).toEqual(error);
  });
});
