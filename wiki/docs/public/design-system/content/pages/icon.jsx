/* Foundations · Icon · Overview / Usage / Library — 원본과 같은 탭 3개
 * 아이콘 파일은 client/src/shared/assets/icon-*.svg 를 assets/icons/ 로 복사해 그대로 써요(따닥 것).
 * 코드의 Icon 컴포넌트처럼 SVG를 mask로 써서 색을 글자 색으로 칠해요. */
const ICON_FILES = [
  ['circle-alert', 4], ['folder', 3], ['check', 3], ['trash', 2], ['scissors', 2], ['plus', 2], ['pencil', 2],
  ['x', 1], ['triangle-alert', 1], ['lightbulb', 1], ['file-text', 1], ['copy', 1], ['circle-check', 1], ['chevron-down', 1],
  ['arrow-right', 0], ['chevron-right', 0], ['clock', 0], ['ellipsis', 0], ['folder-open', 0], ['rotate-ccw', 0],
];
/* 화면 코드에서 <Icon className="size-*"> 로 준 크기와 횟수 (2026-12-20 main) */
const ICON_SIZES_NOW = [[14, 1], [16, 7], [18, 5], [20, 5], [22, 1], [24, 1], [25, 2], [32, 2], [36, 1]];

function IconGlyph({ name, size = 24, color }) {
  const url = 'url(assets/icons/icon-' + name + '.svg)';
  return <span className="icon-glyph" style={{ width: size, height: size, background: color || 'currentColor', WebkitMaskImage: url, maskImage: url }} aria-hidden="true" />;
}

TDS.register('icon.jsx', 'icon', {
  sections: [
    {
      id: 'now', title: '지금 있는 것',
      body: () => (
        <>
          <div className="icon-cover" aria-hidden="true">{ICON_FILES.map(([n]) => <IconGlyph key={n} name={n} />)}</div>
          <ul className="dash">
            <li>아이콘 SVG는 Figma "아이콘/에셋"(386:8160)에 있고, 코드 <code>client/src/shared/assets/</code>에 {ICON_FILES.length}개가 있어요. 모두 24 × 24 그리드, 선 굵기 2예요.</li>
            <li>한 색 아이콘은 <a href="#icon-component">Icon</a> 컴포넌트로 그리고 색은 글자 색(text-*)으로 줘요. 로고 · 그림은 이미지로 넣어요.</li>
            <li>12/19 초안에 Icon 색 변수 5개가 있어요(<a href="#color-semantic--icon">Color · Semantic</a>).</li>
          </ul>
        </>
      ),
    },
    { id: 'rules', title: '규칙', body: () => <EmptyState title="크기 단계 · 선 굵기 · 색 규칙은 아직 없어요." /> },
    progressSection([
      ['디자인 결정', '크기 단계 — 지금 화면 코드는 14 · 16 · 18 · 20 · 22 · 24 · 25 · 32 · 36, 9가지 크기를 써요. 몇 단계로 줄일지(예: 16 · 20 · 24 + 큰 것 하나)'],
      ['디자인 결정', '선 굵기 — 파일은 모두 선 2예요. 작게 줄이면 선이 가늘어 보여요. 크기와 상관없이 2로 둘지, 작은 크기용 1.5를 둘지'],
      ['디자인 결정', '색 — Icon 초안 변수 5개(Primary · Secondary · Tertiary · White · Disabled)로 칠할지, 지금처럼 글자 색(text-*)을 빌려 쓸지'],
      ['디자인 결정', '채운 아이콘 — 지금은 선 아이콘만 있어요. 선택 · 완료 상태에 채운 모양을 둘지'],
      ['디자인 결정', '이름 규칙 — icon-이름.svg 하나뿐이에요. 크기 · 모양(선 · 채움)을 이름에 넣을지'],
      ['화면에서 확인', '안 쓰는 아이콘 6개(arrow-right · chevron-right · clock · ellipsis · folder-open · rotate-ccw)를 지울지'],
      ['코드 반영', 'Icon 컴포넌트에 size 단계를 받는 값을 더하기'],
    ]),
  ],
});

TDS.register('icon.jsx', 'icon-usage', {
  sections: [
    {
      id: 'size', title: '크기',
      description: '지금 화면 코드에서 쓰는 크기예요. 단계는 아직 정하지 않았어요',
      body: () => (
        <>
          <div className="icon-sizes">
            {ICON_SIZES_NOW.map(([px, n]) => (
              <figure key={px} className="icon-sizes__item">
                <span className="icon-sizes__stage"><IconGlyph name="folder" size={px} /></span>
                <figcaption><b>{px}px</b><span className="muted"> · {n}곳</span></figcaption>
              </figure>
            ))}
          </div>
          <p className="small">센 곳: client/src 의 &lt;Icon className="size-*"&gt;. 25px는 size-6.25예요.</p>
        </>
      ),
    },
    {
      id: 'color', title: '색',
      description: '지금은 글자 색을 빌려 써요',
      body: () => (
        <div className="icon-colors">
          {[['#1A1A1A', '기본', 'text-primary'], ['#FF8D23', '브랜드 · 진행', 'text-brand'], ['#E5484D', '오류', 'text-error'], ['#C8C8C8', '비활성', 'text-disabled']].map(([hex, label, code]) => (
            <figure key={code} className="icon-colors__item">
              <span className="icon-sizes__stage"><IconGlyph name="circle-alert" size={24} color={hex} /></span>
              <figcaption><b>{label}</b><Tok>{code}</Tok></figcaption>
            </figure>
          ))}
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', '버튼 · 입력 칸 · 메뉴 안 아이콘 크기를 글자 크기에 맞춰 정할지(예: 글자 16 옆 아이콘 20)'],
      ['디자인 결정', '아이콘만 있는 버튼의 누르는 영역 최소 크기(접근성 기준과 같이 정해요)'],
      ['디자인 결정', '상태별 아이콘 색 — 오류는 빨강, 진행은 주황으로 칠하는 지금 방식을 규칙으로 둘지'],
      ['화면에서 확인', '아이콘 뜻을 글자로 함께 보여 주는 곳과 아이콘만 있는 곳 세기(스크린 리더 이름 포함)'],
    ]),
  ],
});

TDS.register('icon.jsx', 'icon-library', {
  sections: [
    {
      id: 'library', title: '아이콘 · ' + ICON_FILES.length,
      description: '오른쪽 숫자는 화면 코드에서 가져다 쓴 파일 수예요',
      body: () => (
        <div className="icon-library">
          {ICON_FILES.map(([n, c]) => (
            <figure key={n} className="icon-library__item">
              <span className="icon-sizes__stage"><IconGlyph name={n} size={24} /></span>
              <figcaption><code>icon-{n}</code><span className="muted cap">{c ? c + '곳' : '안 씀'}</span></figcaption>
            </figure>
          ))}
        </div>
      ),
    },
    progressSection([
      ['디자인 결정', 'Figma 아이콘/에셋 페이지와 코드 파일 목록을 맞출지 — 두 곳의 이름 · 개수 비교 전이에요'],
      ['디자인 결정', '2사이클 화면에 필요한 아이콘을 이 목록에 더할 때 그리는 규칙(24 그리드 · 선 2 · 끝 둥글게)'],
      ['화면에서 확인', '안 쓰는 6개를 지울지'],
    ]),
  ],
});
