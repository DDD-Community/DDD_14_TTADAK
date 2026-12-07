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
      mock: { generators: [{ type: 'msw', useExamples: true }] },
      override: {
        mutator: { path: 'src/shared/api/client.ts', name: 'apiClient' },
        query: { signal: true },
      },
    },
    hooks: {
      afterAllFilesWrite: [() => wrapMockEnvelopeIn(OUTPUT_DIR), `prettier --write ${OUTPUT_DIR}`],
    },
  },
});
