/* Foundations · Icon · Overview / Usage / Library
 * 2사이클 아이콘: Figma 아이콘/에셋 페이지에서 내보낸 assets/icons/v2/*.svg (TDS.icons)
 * 1사이클 아이콘: client/src/shared/assets/icon-*.svg 를 assets/icons/ 로 복사한 것(ICON_FILES)
 * 둘 다 SVG를 mask로 써서 색을 글자 색으로 칠해요. */
const ICON_FILES = [
  ['circle-alert', 4], ['folder', 3], ['check', 3], ['trash', 2], ['scissors', 2], ['plus', 2], ['pencil', 2],
  ['x', 1], ['triangle-alert', 1], ['lightbulb', 1], ['file-text', 1], ['copy', 1], ['circle-check', 1], ['chevron-down', 1],
  ['arrow-right', 0], ['chevron-right', 0], ['clock', 0], ['ellipsis', 0], ['folder-open', 0], ['rotate-ccw', 0],
];

function IconMask({ url, size, color }) {
  const u = 'url(' + url + ')';
  return <span className="icon-glyph" style={{ width: size, height: size, background: color || 'currentColor', WebkitMaskImage: u, maskImage: u }} aria-hidden="true" />;
}
const IconGlyph = ({ name, size = 24, color }) => <IconMask url={'assets/icons/icon-' + name + '.svg'} size={size} color={color} />;
const IconV2 = ({ file, size = 16, color }) => <IconMask url={'assets/icons/v2/' + file + '.svg'} size={size} color={color} />;
const ICON_COLORS = TDS.semantic.find((g) => g.id === 'icon').tokens;

TDS.register('icon.jsx', 'icon', {
  sections: [
    {
      id: 'now', title: '지금 있는 것',
      body: () => (
        <>
          <div className="icon-cover" aria-hidden="true">{TDS.icons.map((x) => <IconV2 key={x.file} file={x.file} size={24} />)}</div>
          <ul className="dash">
            <li>2사이클 아이콘 {TDS.icons.length}개가 Figma "아이콘/에셋" 페이지에 있어요. 모두 선으로 그렸고 선 굵기는 1.5, 끝은 둥글어요.</li>
            <li>지금 코드에는 1사이클 아이콘 {ICON_FILES.length}개가 있어요(24 그리드, 선 2). 아직 바꾸지 않았어요.</li>
          </ul>
        </>
      ),
    },
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <div style={{ display: 'flex', alignItems: 'center', gap: 20 }}><IconV2 file="check-16" size={14} /><IconV2 file="pencil" size={16} /><IconV2 file="close-20" size={20} /></div>,
            label: '확정 · 크기', title: '16이 기본, 20과 14는 정해진 곳만',
            items: ['20은 나가기(X) · 진행 원 · 체크박스에 써요', '14는 작은 체크에 써요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 16 }}>{ICON_COLORS.filter((t) => t.name !== 'Icon/White').map((t) => <IconV2 key={t.name} file="material" size={24} color={t.hex} />)}</div>,
            label: '확정 · 색', title: 'Icon/* 변수로 칠해요',
            items: ['Primary · Secondary · Tertiary · White · Disabled 5개예요', '버튼 안 아이콘은 버튼 글자와 같은 색이에요'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 20 }}><IconV2 file="home" size={32} /><IconV2 file="trash" size={32} /></div>,
            label: '검토 필요 · 선', title: '선 굵기 1.5',
            items: [TDS.icons.length + '개 모두 1.5로 그렸지만 규칙으로 적혀 있지는 않아요', 'Stroke/Regular(1.5)의 쓰는 곳에 "아이콘 선"이 있어요'],
          },
        ]} />
      ),
    },
    progressSection([
      ['디자인 결정', '선 굵기 1.5를 규칙으로 적을지(DS-10)'],
      ['디자인 결정', '크기 · 이름이 다른 4개 — 아이콘/닫기(27.5), icon-check · icon-lightbulb · icon-plus(24)를 정리할지(DS-10)'],
      ['코드 반영', '2사이클 아이콘 ' + TDS.icons.length + '개를 client/src/shared/assets에 넣고 1사이클 아이콘 지우기'],
      ['코드 반영', '크기를 16 · 20 · 14 세 단계로 맞추기(지금은 14 ~ 36, 9가지)'],
    ], ['크기 16 · 20 · 14', '색 변수 Icon/* 5개', '2사이클 아이콘 ' + TDS.icons.length + '개']),
  ],
});

TDS.register('icon.jsx', 'icon-usage', {
  sections: [
    {
      id: 'size', title: '크기',
      description: 'Figma 파운데이션 페이지에 적힌 규칙이에요',
      body: () => (
        <div className="icon-sizes">
          {[[14, 'check-16', '작은 체크'], [16, 'pencil', '기본'], [20, 'close-20', '나가기 · 진행 원 · 체크박스']].map(([px, f, use]) => (
            <figure key={px} className="icon-sizes__item">
              <span className="icon-sizes__stage"><IconV2 file={f} size={px} /></span>
              <figcaption><b>{px}px</b><span className="muted"> · {use}</span></figcaption>
            </figure>
          ))}
        </div>
      ),
    },
    {
      id: 'color', title: '색',
      description: '쓰는 곳은 Figma 변수 설명에 적힌 말이에요',
      body: () => (
        <div className="icon-colors">
          {ICON_COLORS.map((t) => (
            <figure key={t.name} className="icon-colors__item">
              <span className="icon-sizes__stage" style={t.hex === '#FFFFFF' ? { background: '#1A1A1A' } : undefined}><IconV2 file="material" size={24} color={t.hex} /></span>
              <figcaption><b>{t.name}</b><span className="muted cap">{t.use}</span></figcaption>
            </figure>
          ))}
        </div>
      ),
    },
    {
      id: 'button', title: '누르는 영역',
      body: () => <p>아이콘만 있는 버튼(닫기 · 사이드바 여닫기)은 16 · 20 아이콘을 32 × 32, Radius/8 칸에 넣어요. 색과 상태는 <a href="#states-usage">State · Usage</a>에 있어요.</p>,
    },
    progressSection([
      ['디자인 결정', '아이콘 버튼 32 × 32의 포커스 모습 — 지금은 변형이 없어요'],
      ['화면에서 확인', '아이콘만 있는 곳마다 스크린 리더가 읽을 이름이 정해졌는지'],
      ['코드 반영', '아이콘 색을 글자 색 대신 Icon/* 변수로 칠하기'],
    ], ['크기별 쓰는 곳', '색별 쓰는 곳']),
  ],
});

TDS.register('icon.jsx', 'icon-library', {
  sections: [
    {
      id: 'library', title: '2사이클 아이콘 · ' + TDS.icons.length,
      description: 'Figma 이름과 그린 크기예요. 누르면 Figma에서 열려요',
      body: () => (
        <div className="icon-library">
          {TDS.icons.map((x) => (
            <figure key={x.file} className="icon-library__item">
              <span className="icon-sizes__stage"><IconV2 file={x.file} size={24} /></span>
              <figcaption><a className="link" href={figmaNode(x.node)} target="_blank" rel="noopener">{x.name.replace('아이콘/', '')}</a><span className="muted cap">{x.size}</span></figcaption>
            </figure>
          ))}
        </div>
      ),
    },
    {
      id: 'code', title: '지금 코드의 아이콘 · ' + ICON_FILES.length,
      description: '1사이클 아이콘이에요. 숫자는 화면 코드에서 가져다 쓴 파일 수(2026-12-20에 셈)예요',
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
      ['디자인 결정', '이름 규칙 — "아이콘/이름"과 "icon-이름"이 섞여 있어요(DS-10)'],
      ['코드 반영', '1사이클 아이콘을 2사이클 아이콘으로 바꾸기'],
    ], ['2사이클 아이콘 목록 ' + TDS.icons.length + '개']),
  ],
});
