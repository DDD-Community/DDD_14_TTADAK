/* 따닥 화면 그림 — 그림·사진 파일 없이 CSS로 그려요.
 * 원본(빙글)의 앱 화면 그림을 쓰지 않고, 따닥 웹(데스크톱) "내 자료" 화면과 코드의 실제 문구 · 그림자 값으로 그려요.
 * 문구 출처: pages/home/HomePage.tsx(삭제 확인 · 토스트), MaterialCardItem.tsx(더보기 메뉴)
 * 그림자 값: client/src/index.css --shadow-menu · --shadow-drag · --shadow-dialog · --shadow-toast */
const SCENE_SHADOW = {
  menu: '0 8px 24px 0 rgb(0 0 0 / 0.08)',
  drag: '0 16px 40px 0 rgb(0 0 0 / 0.14)',
  dialog: '0 12px 40px 0 rgb(0 0 0 / 0.12)',
  toast: '0 8px 24px 0 rgb(0 0 0 / 0.18)',
  glowBrand: '0 0 48px 12px rgb(255 141 35 / 0.22)',
  glowError: '0 0 48px 12px rgb(229 72 77 / 0.22)',
};

/* 현행 코드에서 보이는 겹침 순서. 층 이름 · 개수는 아직 정하지 않았어요(Elevation 남은 결정) */
const ELEV_LAYERS = [
  { id: 'base', name: '바탕', what: '자료 카드 · 회차 카드 · 필사 카드', how: '그림자 없음 · 1px 테두리', code: 'border-default' },
  { id: 'menu', name: '떠 있는 메뉴', what: '자료 카드의 더보기 메뉴(이름 바꾸기 · 삭제)', how: '흰 면 · 테두리 · 그림자', code: 'shadow-menu' },
  { id: 'drag', name: '끄는 중 · 안내', what: '회차를 끄는 동안의 회차 카드, 튜토리얼 말풍선', how: '흰 면 · 그림자', code: 'shadow-drag' },
  { id: 'dialog', name: '모달', what: '확인 다이얼로그(자료 삭제 등)', how: '뒤를 검정 60% · 흐림 10px로 덮고, 흰 면 · 그림자', code: 'shadow-dialog' },
  { id: 'toast', name: '토스트', what: '결과 알림(경고는 빨강)', how: '주황 면 · 흰 글자 · 그림자, 맨 위', code: 'shadow-toast' },
];

function SceneBar({ w, tone }) {
  return <span className="scene-bar" style={{ width: w }} data-tone={tone} />;
}

function SceneCard({ title, dim }) {
  return (
    <span className="scene-card" data-dim={dim ? 'true' : undefined}>
      <span className="scene-card__title">{title}</span>
      <SceneBar w="60%" />
      <SceneBar w="40%" tone="soft" />
    </span>
  );
}

/* 데스크톱 웹 "내 자료" 화면에 겹침을 upTo 까지 쌓아 그려요 */
function ElevScene({ upTo }) {
  const idx = ELEV_LAYERS.findIndex((l) => l.id === upTo);
  const on = (id) => ELEV_LAYERS.findIndex((l) => l.id === id) <= idx;
  const hl = (id) => (id === upTo ? 'true' : undefined);
  return (
    <div className="scene scene--web" aria-hidden="true">
      <span className="scene__chrome"><i /><i /><i /></span>
      <span className="scene__body">
        <span className="scene__head"><span className="scene__logo">따닥</span><span className="scene__nav">내 자료</span></span>
        <span className="scene__title">내 자료</span>
        <span className="scene__grid" data-hl={hl('base')}>
          <SceneCard title="한국사_핵심정리" />
          <SceneCard title="자료 2" />
          <SceneCard title="자료 3" />
        </span>
        {on('menu') && (
          <span className="scene-menu" data-hl={hl('menu')} style={{ boxShadow: SCENE_SHADOW.menu }}>
            <span>이름 바꾸기</span><span className="scene-menu__danger">삭제</span>
          </span>
        )}
        {on('drag') && (
          <span className="scene-drag" data-hl={hl('drag')} style={{ boxShadow: SCENE_SHADOW.drag }}>
            <span className="scene-card__title">회차 2</span><SceneBar w="70%" />
          </span>
        )}
        {on('dialog') && (
          <>
            <span className="scene-dim" />
            <span className="scene-dialog" data-hl={hl('dialog')} style={{ boxShadow: SCENE_SHADOW.dialog }}>
              <b>자료를 삭제할까요?</b>
              <span>이 자료와 필사 기록이 모두 지워져요. 되돌릴 수 없어요.</span>
              <span className="scene-dialog__btns"><span>취소</span><span data-tone="danger">삭제</span></span>
            </span>
          </>
        )}
        {on('toast') && <span className="scene-toast" data-hl={hl('toast')} style={{ boxShadow: SCENE_SHADOW.toast }}>자료를 삭제했어요</span>}
      </span>
    </div>
  );
}

function ElevLayerExplorer() {
  const [upTo, setUpTo] = React.useState('toast');
  return (
    <div className="scene-explorer">
      <div className="scene-picker" role="group" aria-label="겹침 고르기">
        {ELEV_LAYERS.map((l, i) => (
          <button key={l.id} type="button" className="scene-picker__btn" aria-pressed={upTo === l.id} onClick={() => setUpTo(l.id)} onMouseEnter={() => setUpTo(l.id)} onFocus={() => setUpTo(l.id)}>
            <span className="scene-picker__num">{i + 1}</span>
            <span className="scene-picker__text"><b>{l.name}</b><span>{l.what}</span></span>
          </button>
        ))}
      </div>
      <ElevScene upTo={upTo} />
    </div>
  );
}

/* 그림자를 쓰는 곳 · 안 쓰는 곳 견본 */
function SceneShadowSample({ kind }) {
  if (kind === 'menu') return <span className="scene-menu scene-menu--inline" style={{ boxShadow: SCENE_SHADOW.menu }}><span>이름 바꾸기</span><span className="scene-menu__danger">삭제</span></span>;
  if (kind === 'toast') return <span className="scene-toast scene-toast--inline" style={{ boxShadow: SCENE_SHADOW.toast }}>자료를 삭제했어요</span>;
  if (kind === 'glow') return <span className="scene-trace" style={{ boxShadow: SCENE_SHADOW.glowBrand }}><SceneBar w="80%" tone="brand" /><SceneBar w="55%" tone="brand" /></span>;
  if (kind === 'glowError') return <span className="scene-trace scene-trace--error" style={{ boxShadow: SCENE_SHADOW.glowError }}><SceneBar w="80%" /><SceneBar w="55%" /></span>;
  return <SceneCard title="한국사_핵심정리" />;
}
