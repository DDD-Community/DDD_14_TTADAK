/* 따닥 화면 그림 — 그림·사진 파일 없이 CSS로 그려요.
 * Figma "(d) 2사이클 UI - 최종본"의 1.1 내 자료 · 0.5 설정 창을 줄여 그린 것이에요. 이메일은 회색 막대로 바꿨어요.
 * 그림자 값: data/tokens.js 의 TDS.shadowsInUse */
const sceneShadow = (name) => (TDS.shadowsInUse.find((s) => s.name === name) || {}).css;

/* 최종본 화면에서 겹쳐 보이는 것. 층 이름 · 개수는 Figma에 적혀 있지 않아요(Elevation 남은 결정) */
const ELEV_LAYERS = [
  { id: 'base', name: '바탕', what: '자료 카드 · 회차 카드 · 사이드바', how: '그림자 없음 · 1px 테두리(Border/Default)', color: 'Border/Default', screen: '1.1-1' },
  { id: 'menu', name: '사용자 메뉴', what: '사이드바 아래에서 위로 떠요', how: '흰 면 · 라운드 12 · 그림자 0 5 20', color: 'Shadow Color/Menu', screen: '1.1-9' },
  { id: 'dialog', name: '설정 창 · 모달', what: '화면 가운데. 뒤를 막으로 덮어요', how: '설정 창은 그림자 0 16 48, 모달은 그림자 없음', color: 'Overlay/Backdrop', screen: '0.5-1 · 1.1-5' },
  { id: 'toast', name: '스낵바', what: '화면 오른쪽 위. 3초 뒤 사라져요', how: '색 있는 면 · 흰 글자 · 그림자 없음', color: 'Status/Error', screen: '4.1-6 · 3.2-19' },
];

function SceneBar({ w, tone }) {
  return <span className="scene-bar" style={{ width: w }} data-tone={tone} />;
}

function SceneCard({ title, now, pct = 0 }) {
  return (
    <span className="scene-card" data-now={now ? 'true' : undefined}>
      <span className="scene-card__title">{title}</span>
      <SceneBar w="60%" tone="soft" />
      {pct ? <SceneBar w={pct + '%'} tone="brand" /> : <SceneBar w="100%" tone="soft" />}
    </span>
  );
}

function SceneUserMenu({ inline }) {
  return (
    <span className={'scene-menu' + (inline ? ' scene-menu--inline' : '')} style={{ boxShadow: sceneShadow('사용자 메뉴') }}>
      <span><span className="scene-avatar">N</span><SceneBar w="60%" /></span>
      <span>로그아웃</span>
    </span>
  );
}

function SceneSetting({ inline, hl }) {
  return (
    <span className={'scene-setting' + (inline ? ' scene-setting--inline' : '')} data-hl={hl} style={{ boxShadow: sceneShadow('설정 창') }}>
      <span className="scene-setting__nav"><span data-on="true">프로필</span><span>일반</span></span>
      <span className="scene-setting__main"><b>프로필 설정</b><span className="scene-setting__card"><span className="scene-avatar" data-size="lg">N</span><SceneBar w="60%" /></span></span>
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
        <span className="scene__side">
          <span className="scene__logo">tadak</span>
          <span data-on="true">홈</span><span>한국사_핵심정리</span><span>행정법 총론 3장</span>
          <span className="scene__user"><span className="scene-avatar">N</span><SceneBar w="60%" /></span>
        </span>
        <span className="scene__title">내 자료</span>
        <span className="scene__grid" data-hl={hl('base')}>
          <SceneCard title="한국사_핵심정리" now pct={25} />
          <SceneCard title="행정법 총론 3장" pct={50} />
          <SceneCard title="생명과학 유전" />
        </span>
        {on('menu') && <span data-hl={hl('menu')} className="scene-menu-wrap"><SceneUserMenu /></span>}
        {on('dialog') && <><span className="scene-dim" /><SceneSetting hl={hl('dialog')} /></>}
        {on('toast') && <span className="scene-snack" data-hl={hl('toast')}>붙여넣기를 사용할 수 없어요. 직접 필사해주세요.</span>}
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
  if (kind === 'menu') return <SceneUserMenu inline />;
  if (kind === 'setting') return <SceneSetting inline />;
  if (kind === 'modal') return <span className="scene-modal"><b>한국사_핵심정리를 삭제할까요?</b><span>이 자료와 필사 기록이 지워져요.</span><span className="scene-dialog__btns"><span>취소</span><span data-tone="danger">삭제하기</span></span></span>;
  if (kind === 'login') return <span className="scene-login" style={{ boxShadow: sceneShadow('로그인 상자') }}>로그인<span>Google로 계속하기</span></span>;
  if (kind === 'side') return <span className="scene-floatside" style={{ boxShadow: sceneShadow('떠 있는 사이드바') }}><SceneBar w="70%" /><SceneBar w="90%" tone="soft" /><SceneBar w="80%" tone="soft" /></span>;
  if (kind === 'toast') return <span className="scene-snack scene-snack--inline" data-tone="info">안내 스낵바</span>;
  if (kind === 'correct') return <span className="scene-trace" style={{ boxShadow: sceneShadow('빈칸 카드 · 정답') }}><SceneBar w="80%" tone="brand" /><SceneBar w="55%" tone="soft" /></span>;
  if (kind === 'wrong') return <span className="scene-trace scene-trace--error" style={{ boxShadow: sceneShadow('빈칸 카드 · 오답') }}><SceneBar w="80%" /><SceneBar w="55%" tone="soft" /></span>;
  return <SceneCard title="한국사_핵심정리" now pct={25} />;
}
