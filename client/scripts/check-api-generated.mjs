import { execFileSync } from 'node:child_process';

const GENERATED = 'src/shared/api/generated';
const changed = execFileSync('git', ['status', '--porcelain', '--', GENERATED], {
  encoding: 'utf8',
}).trim();

if (changed) {
  console.error(
    `생성된 API 코드가 openapi 스펙과 다릅니다. client/에서 pnpm api:generate를 실행하고 결과를 커밋하세요.\n${changed}`,
  );
  process.exit(1);
}
console.log('생성된 API 코드가 openapi 스펙과 같습니다.');
