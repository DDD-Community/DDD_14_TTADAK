import { delay, http, HttpResponse, type AnyHandler } from 'msw';

import { defaultDraft, regeneratedDraft, wholeDraft } from '@/app/mocks/sampleDraft';
import type { GetDraft200 } from '@/shared/api/generated/model/getDraft200';
import type { MaterialStatus } from '@/shared/api/generated/model/materialStatus';

/**
 * 개발용 가짜 서버(`pnpm dev:mock`). 자료 이름에 아래 낱말을 넣으면 그 경우를 흉내 낸다.
 * - "실패": 처음 나누기가 실패한다(3.3). [다시 나누기]는 성공하고, [나누지 않고 시작]은 1회차로 끝난다.
 * - "느림": 나누는 중이 끝나지 않아 2분 뒤 실패 화면이 나온다.
 * - "재실패": 회차 확인에서 [전체 다시 나누기]가 실패해 앞 목록이 남는다.
 * - "401": 업로드가 로그인 필요(401)로 거절된다.
 * `/materials/401/split`로 바로 가면 처리 상태 조회가 401로 거절된다.
 */

type Material = {
  title: string;
  /** 앞으로 처리 상태 조회가 차례로 답할 값. 끝나면 마지막 값을 되풀이한다. */
  queue: MaterialStatus[];
  draft: GetDraft200;
  isSplitSucceeded: boolean | null;
};

const materials = new Map<number, Material>();
let nextId = 1;

const ok = (data: unknown, status = 200) =>
  HttpResponse.json({ result: 'SUCCESS', data, error: null }, { status });

const fail = (status: number, code: string, message: string, data: unknown = null) =>
  HttpResponse.json(
    { result: 'ERROR', data: null, error: { status, code, message, data } },
    { status },
  );

const notFound = () => fail(404, 'DEFAULT_NOT_FOUND', '자료를 찾을 수 없습니다.');

const SPLITTING: MaterialStatus[] = ['SPLITTING', 'SPLITTING'];

const findMaterial = (id: string) => materials.get(Number(id));

export const handlers: AnyHandler[] = [
  http.post('*/materials', async ({ request }) => {
    await delay(600);
    const form = await request.formData();
    const titleField = form.get('title');
    const title = typeof titleField === 'string' ? titleField : '자료';
    if (title.includes('401')) return fail(401, 'DEFAULT_UNAUTHENTICATED', '로그인이 필요합니다.');
    const materialId = nextId++;
    // "재실패"에도 "실패"가 들어 있어 따로 본다.
    const failsFirst = title.includes('실패') && !title.includes('재실패');
    const queue: MaterialStatus[] = title.includes('느림')
      ? ['EXTRACTING', 'SPLITTING']
      : ['EXTRACTING', ...SPLITTING, failsFirst ? 'FAILED' : 'DRAFT'];
    materials.set(materialId, {
      title,
      queue,
      draft: defaultDraft(title),
      isSplitSucceeded: null,
    });
    return ok({ materialId, status: 'EXTRACTING' }, 202);
  }),

  http.get('*/materials/:materialId/status', async ({ params }) => {
    await delay(200);
    if (params.materialId === '401') {
      return fail(401, 'DEFAULT_UNAUTHENTICATED', '로그인이 필요합니다.');
    }
    const material = findMaterial(String(params.materialId));
    if (!material) return notFound();
    const status =
      (material.queue.length > 1 ? material.queue.shift() : material.queue[0]) ?? 'DRAFT';
    const done = status === 'DRAFT' || status === 'FAILED' || status === 'CONFIRMED';
    return ok({
      status,
      isSplitSucceeded: done
        ? status === 'FAILED'
          ? false
          : (material.isSplitSucceeded ?? true)
        : null,
      failureReason: status === 'FAILED' ? 'SPLIT_FAILED' : null,
      failedFileName: null,
    });
  }),

  http.get('*/materials/:materialId/draft', async ({ params }) => {
    await delay(300);
    const material = findMaterial(String(params.materialId));
    if (!material) return notFound();
    if (material.queue[0] !== 'DRAFT') {
      return fail(409, 'MATERIAL_DRAFT_NOT_READY', '초안이 아직 없습니다.');
    }
    return ok(material.draft);
  }),

  http.post('*/materials/:materialId/splits', async ({ params, request }) => {
    await delay(400);
    const material = findMaterial(String(params.materialId));
    if (!material) return notFound();
    const current = material.queue[0];
    if (current !== 'DRAFT' && current !== 'FAILED') {
      return fail(409, 'MATERIAL_NOT_SPLITTABLE', '아직 나누는 중입니다.');
    }
    const body: unknown = await request.json();
    const splitMethod =
      typeof body === 'object' && body !== null && 'splitMethod' in body
        ? body.splitMethod
        : 'AUTO';
    if (splitMethod === 'NONE') {
      material.queue = ['REFINING', 'REFINING', 'DRAFT'];
      material.draft = wholeDraft(material.title);
      material.isSplitSucceeded = true;
    } else if (current === 'DRAFT' && material.title.includes('재실패')) {
      // 다시 나누기가 실패하면 서버는 앞 초안을 남기고 isSplitSucceeded를 false로 답한다(LOG-508).
      material.queue = [...SPLITTING, 'DRAFT'];
      material.isSplitSucceeded = false;
    } else {
      material.queue = [...SPLITTING, 'DRAFT'];
      material.draft =
        current === 'DRAFT' ? regeneratedDraft(material.title) : defaultDraft(material.title);
      material.isSplitSucceeded = true;
    }
    return ok({ materialId: Number(params.materialId), status: material.queue[0] }, 202);
  }),

  http.post('*/materials/:materialId/confirmation', async ({ params, request }) => {
    await delay(500);
    const material = findMaterial(String(params.materialId));
    if (!material) return notFound();
    if (material.queue[0] !== 'DRAFT') {
      return fail(409, 'MATERIAL_NOT_DRAFT', '확정할 수 없는 자료입니다.');
    }
    const body: unknown = await request.json();
    const sections =
      typeof body === 'object' &&
      body !== null &&
      'sections' in body &&
      Array.isArray(body.sections)
        ? body.sections.map((item: unknown) =>
            typeof item === 'object' && item !== null && 'content' in item
              ? String(item.content)
              : '',
          )
        : [];
    // 서버 규칙: 회차가 2개 이상이면 회차마다 600자 이상 1,800자 이하(SEC-25).
    if (sections.length > 1) {
      const errors = sections.flatMap((content, index) => {
        const length = content.replace(/\n/g, '').length;
        return length < 600 || length > 1800
          ? [{ field: `sections[${index}].content`, reason: '600자 이상 1,800자 이하여야 합니다.' }]
          : [];
      });
      if (errors.length > 0) {
        return fail(
          400,
          'DEFAULT_VALIDATION_FAILED',
          '입력값이 올바르지 않습니다.',
          errors.slice(0, 1),
        );
      }
    }
    material.queue = ['CONFIRMED'];
    return ok({
      materialId: Number(params.materialId),
      status: 'CONFIRMED',
      sectionCount: sections.length,
    });
  }),
];
