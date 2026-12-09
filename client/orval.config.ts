import { defineConfig } from 'orval';

import { unwrapEnvelope } from './orval/unwrap-envelope.ts';
import { wrapMockEnvelopeIn } from './orval/wrap-mock-envelope.ts';

const OUTPUT_DIR = 'src/shared/api/generated';

// 규칙과 쓰는 법: docs/specs/client-api.md
export default defineConfig({
  ttadak: {
    input: {
      target: '../server/docs/api/openapi.yml',
      override: { transformer: unwrapEnvelope },
    },
    output: {
      mode: 'tags-split',
      target: OUTPUT_DIR,
      schemas: `${OUTPUT_DIR}/model`,
      client: 'react-query',
      httpClient: 'axios',
      clean: true,
      formatter: 'prettier',
      mock: { generators: [{ type: 'msw', useExamples: true }] },
      override: {
        mutator: { path: 'src/shared/api/client.ts', name: 'apiClient' },
        query: { signal: true },
      },
    },
    hooks: {
      // Orval은 훅의 예외를 로그만 남기고 성공으로 끝낸다. 깨진 mock이 넘어가지 않도록 종료 코드를 직접 남긴다.
      afterAllFilesWrite: [
        () => {
          try {
            wrapMockEnvelopeIn(OUTPUT_DIR);
          } catch (error) {
            process.exitCode = 1;
            throw error;
          }
        },
      ],
    },
  },
});
