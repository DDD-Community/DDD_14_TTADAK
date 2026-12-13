// 로컬 DB·서버·client 개발 서버를 함께 띄운다 (pnpm dev:all). macOS·Linux용이다.
//   1. server/의 docker compose로 PostgreSQL을 띄우고 healthy가 될 때까지 기다린다.
//   2. 서버(./gradlew bootRun)와 client 개발 서버(pnpm dev)를 함께 실행하고, 줄마다 [server]·[client]를 붙여 보여 준다.
//   3. 하나가 끝나거나 Ctrl+C를 누르면 둘 다 끝낸다. 10초 안에 끝나지 않으면 강제로 끝낸다.
//      DB 컨테이너는 남겨 둔다(다음 실행이 빠르다).
// Spring 앱은 Gradle daemon이 띄우므로, 이 스크립트가 끝난 뒤 daemon이 취소를 알아채고 조금 늦게 멈춘다.
import { spawn, spawnSync } from 'node:child_process';
import path from 'node:path';
import { createInterface } from 'node:readline';
import { fileURLToPath } from 'node:url';

const clientDir = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const serverDir = path.resolve(clientDir, '../server');
const FORCE_KILL_AFTER_MS = 10_000;

const db = spawnSync('docker', ['compose', 'up', '-d', '--wait'], {
  cwd: serverDir,
  stdio: 'inherit',
});
if (db.status !== 0) {
  console.error(
    '\nDB를 띄우지 못했습니다. Docker(OrbStack, Docker Desktop 등)가 켜져 있는지 확인하세요.',
  );
  process.exit(db.status ?? 1);
}

const colors = { server: '\x1b[35m', client: '\x1b[36m' };
const children = [];
const closed = new Set();
let exitCode = 0;
let stopping = false;

// 자식을 프로세스 그룹째 끈다. `pnpm dev`는 셸로 vite를 띄우므로 pnpm만 끄면 vite가 남는다.
const killGroup = (child, signal) => {
  try {
    process.kill(-child.pid, signal);
  } catch {
    // 그룹이 이미 끝났거나 spawn에 실패해 pid가 없다.
  }
};

const stopAll = () => {
  if (stopping) return;
  stopping = true;
  for (const child of children) killGroup(child, 'SIGTERM');
  // SIGTERM에 반응하지 않는 자식이 있으면 기다린 뒤 강제로 끝낸다.
  setTimeout(() => {
    for (const child of children) killGroup(child, 'SIGKILL');
  }, FORCE_KILL_AFTER_MS).unref();
};

const finishIfAllClosed = (child) => {
  closed.add(child);
  if (closed.size === children.length) process.exit(exitCode);
};

const run = (name, command, args, cwd) => {
  // 출력을 파이프로 받으면 TTY가 아니라 색을 끄는 도구가 있어 FORCE_COLOR로 켠다.
  // detached로 그룹을 따로 만들어 그룹째 끌 수 있게 한다. 그래서 터미널의 Ctrl+C는 이 스크립트만 받는다.
  const child = spawn(command, args, {
    cwd,
    env: { ...process.env, FORCE_COLOR: '1' },
    detached: true,
  });
  const prefix = `${colors[name]}[${name}]\x1b[0m `;
  for (const stream of [child.stdout, child.stderr]) {
    createInterface({ input: stream }).on('line', (line) => console.log(prefix + line));
  }
  // exit에서 정리한다. close는 파이프를 물려받은 손자(vite 등)까지 끝나야 오므로, 손자가 남으면 오지 않는다.
  child.on('exit', (code, signal) => {
    if (!stopping) {
      console.log(`${prefix}끝남 (${signal ?? code}). 나머지도 끝냅니다.`);
      // 신호로 죽었으면 code가 null이라 실패로 본다.
      if (code !== 0) exitCode = code ?? 1;
    }
    stopAll();
  });
  // 끝내는 것은 close에서 한다. exit 뒤에도 남은 출력(스택 트레이스 등)을 다 보여 주기 위해서다.
  child.on('close', () => finishIfAllClosed(child));
  child.on('error', (error) => {
    console.error(`${prefix}실행하지 못했습니다: ${error.message}`);
    exitCode ||= 1;
    stopAll();
    finishIfAllClosed(child);
  });
  children.push(child);
};

// 같은 Ctrl+C가 터미널과 pnpm에서 두 번 올 수 있다. stopAll은 한 번만 동작한다.
process.on('SIGINT', stopAll);
process.on('SIGTERM', stopAll);
// 터미널 탭을 닫으면 자식은 다른 그룹이라 신호를 받지 못하고 남는다. 여기서 받아 끈다.
process.on('SIGHUP', stopAll);

run('server', './gradlew', ['bootRun'], serverDir);
run('client', 'pnpm', ['dev'], clientDir);
