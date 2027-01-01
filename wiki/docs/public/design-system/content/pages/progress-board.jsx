/* Progress Board · Overview — 리뉴얼 로드맵 · 2사이클에서 바뀐 것 · 출발점 · 문서별 진행 상황 · 결정 남은 항목
 * 상태는 완료 · 진행중 · 시작 전 3개예요.
 * - 출발점: 리뉴얼 전에 이미 있던 것. 로드맵에는 넣지 않아요.
 * - CYCLE2: 1사이클 → 2사이클에서 달라진 값.
 * - 로드맵 STEP: 할 일과 지금 상태. 상태를 바꾸면 ROADMAP_DATE도 같이 고쳐요.
 * - note는 읽자마자 뜻이 통하게 "무엇을 · 어디까지"로 써요. 내부 번호(DS-xx)만 적지 않아요. */
const ROADMAP_STATUSES = { done: '완료', doing: '진행중 · 결정 남음', todo: '시작 전' };
const ROADMAP_DATE = '2027.01.02';

const ORIGIN = [
  {
    title: 'Figma', sub: '파운데이션 페이지 · 컴포넌트 페이지',
    items: [
      ['색 변수 71개', '역할 39 · 원색 29 · 숫자 3, 12/19 초안 26개 포함'],
      ['텍스트 스타일 22개', 'Pretendard Variable, 행간 160%'],
      ['간격 · 라운드 · 선 변수 50개', 'Spacing 25 · Radius 17 · Stroke 3 · 이름 없음 5'],
      ['효과 스타일 14개 · 그라데이션 5개', '그림자 · 빛 · 포커스 · 흐림'],
      ['컴포넌트 세트 35개', '1사이클 화면을 그리며 만든 것'],
    ],
  },
  {
    title: '코드', sub: 'client/src',
    items: [
      ['토큰을 index.css로 옮김', '12/05 색 · 글꼴 · 라운드, 12/08 그림자 · 애니메이션'],
      ['공용 컴포넌트 15개', 'shared/ui — 버튼, 입력 칸, 다이얼로그, 토스트 등'],
      ['값 직접 쓰기 막기', 'lint가 bg-[#…] 같은 값을 막음'],
    ],
  },
  {
    title: '화면', sub: '1사이클',
    items: [
      ['화면 25개 설계', '위키 화면 설계서 7묶음'],
      ['1사이클 UI 최종', 'Figma 페이지, 문구의 기준'],
    ],
  },
  {
    title: '문서', sub: '위키 · 이 사이트',
    items: [
      ['Figma 값을 옮겨 적음', '12/19 위키 디자인 시스템 탭'],
      ['정할 항목 10개 정리', '"결정 남은 항목" 표'],
      ['디자인 시스템 사이트', '12/20 위키에서 분리'],
    ],
  },
];

/* [무엇, 1사이클(2026-12-20), 2사이클(2027-01-02)] */
const CYCLE2 = [
  ['대표 색 · 보조 색', '주황 #FF8D23 · 보라 #9361E5', '파랑 #1395FF · 슬레이트 #4F616F'],
  ['색 변수', '71개(역할 39 · 원색 29 · 숫자 3)', SEMANTIC_ALL.length + PALETTE_COUNT + TDS.shadowColors.length + '개(역할 ' + SEMANTIC_ALL.length + ' · 원색 ' + PALETTE_COUNT + ' · 그림자 색 ' + TDS.shadowColors.length + ')'],
  ['글자', '텍스트 스타일 22개, 변수 없음', '텍스트 스타일 ' + TDS.typeStyles.length + '개, 글자 변수 30개. 줄 높이를 px로'],
  ['간격 · 라운드 · 선 변수', '50개(이름 없음 5 포함)', TDS.spacing.length + TDS.radius.length + TDS.stroke.length + '개. 쓰는 곳을 적고 이름 없는 변수를 지움'],
  ['효과 · 그라데이션', '14개 · 5개', TDS.effectStyles.length + TDS.blurs.length + '개 · ' + TDS.gradients.length + '개. 옛 효과 5개가 남아 있음'],
  ['컴포넌트', '세트 35개', TDS.figmaComponents.reduce((n, g) => n + g.items.length, 0) + '개(세트 46 · 낱개 6)'],
  ['화면', '25개(위키 화면 설계서)', TDS.screens.reduce((n, g) => n + g.rows.length, 0) + '개(최종본 ' + TDS.screens.length + '묶음, 상태별 화면 포함)'],
  ['코드', '토큰 · 공용 컴포넌트 15개', '그대로. 2사이클 값은 아직 옮기지 않음'],
];

const ROADMAP = {
  stages: [
    {
      id: 'step-1', label: 'STEP 1  디자인', sub: 'Foundation → Components → 화면',
      columns: [
        {
          num: '01', title: 'Foundation', sub: '토큰과 기본 규칙',
          items: [
            { title: '디자인 토큰 구조', note: '팔레트 → 역할 2단으로 나눔 / 쓰임 범위 · 팔레트 직접 사용 정리 남음', status: 'doing' },
            { title: 'Color', note: '파랑 · 슬레이트 체계와 역할 26개 정함 / 버튼 · 작은 글자 대비 결정 남음', status: 'doing' },
            { title: 'Typography', note: '글자 변수 30개와 굵기 2가지 정함 / 겹치는 스타일 정리 남음', status: 'doing' },
            { title: 'Spacing · Radius', note: '간격 26 · 라운드 13 · 선 4와 쓰는 곳을 정함', status: 'done' },
            { title: 'Iconography', note: '크기 16 · 20 · 14와 색 정함 / 선 굵기 · 이름 정리 남음', status: 'doing' },
            { title: 'States', note: '버튼 상태 5개와 포커스 정함 / 입력 칸 · 선택 상태 남음', status: 'doing' },
            { title: 'Elevation', note: '그림자 색 9개 변수로 정함 / 스타일 등록 · 쓰는 기준 남음', status: 'doing' },
            { title: 'Layout · Motion', note: '1920 · 1470 여백 정함 / 움직임 길이 · 곡선은 시작 전', status: 'doing' },
          ],
        },
        {
          num: '02', title: 'Components', sub: '공통 · 서비스 컴포넌트 스펙',
          items: [
            { title: '컴포넌트 목록 · 우선순위', note: 'Figma 52개 ↔ 코드 19개 맞댐 / 우선순위는 정하기 전', status: 'doing' },
            { title: '우선 컴포넌트', note: '버튼 · 모달 · 스낵바의 크기 · 색이 Figma에 있음 / 이름 방식 남음', status: 'doing' },
            { title: '나머지 공통 컴포넌트', note: '입력 칸 · 체크박스 등이 Figma에 있음 / 포커스 · 오류 상태 남음', status: 'doing' },
            { title: '서비스 컴포넌트', note: '자료 카드 · 회차 · 빈칸 · 업로드가 Figma에 있음 / 대비 결정 남음', status: 'doing' },
            { title: '접근성 기준', note: '글자 대비 기준은 파운데이션에 적힘 / 키보드 포커스 · 스크린 리더 문구 남음', status: 'doing' },
          ],
        },
        {
          num: '03', title: '화면 적용 · 점검', sub: '실제 화면에 입혀 보며 검증',
          items: [
            { title: '적용 화면 순서 정하기', note: '최종본 10묶음 160개를 모두 그림 / 코드에 입힐 순서 남음', status: 'doing' },
            { title: '주요 화면 적용', note: '새 색으로 그림 / 스타일 없는 글자 73% · 팔레트 직접 사용 정리 남음', status: 'doing' },
            { title: '빠진 토큰 · 컴포넌트 보완', note: '화면에서 찾은 빈 곳 15개를 결정 남은 항목에 더함', status: 'doing' },
            { title: '디자인 점검 · 확정', note: '화면 단위 리뷰 후 개발에 넘기기', status: 'todo' },
          ],
        },
      ],
    },
    {
      id: 'step-2', label: 'STEP 2  코드', sub: '앱 적용',
      columns: [
        {
          num: '04', title: '코드 적용', sub: '디자인 확정분을 앱에 반영',
          items: [
            { title: '토큰 코드 반영', note: 'index.css를 2사이클 이름 · 값으로 바꾸기. 지금은 1사이클 값', status: 'todo' },
            { title: '공통 컴포넌트 반영', note: '우선 컴포넌트부터 shared/ui 교체', status: 'todo' },
            { title: '화면 단위 마이그레이션', note: '03에서 정한 순서대로 화면 교체', status: 'todo' },
            { title: '레거시 정리', note: '값을 직접 쓴 곳 · 안 쓰는 토큰 지우기', status: 'todo' },
            { title: '배포 계획', note: '웹 배포 일정에 맞춰 나눠 내기', status: 'todo' },
          ],
        },
      ],
    },
    {
      id: 'step-3', label: 'STEP 3  점검', sub: '최종 QA',
      columns: [
        {
          num: '05', title: '최종 점검', sub: '출시 전 확인',
          items: [
            { title: '디자인 ↔ 코드 일치 확인', note: '화면별로 Figma와 비교, 토큰 값까지', status: 'todo' },
            { title: '접근성 점검', note: '대비, 키보드 포커스, 스크린 리더', status: 'todo' },
            { title: '브라우저 · 화면 크기 점검', note: '데스크톱 웹 1920 · 1470 기준', status: 'todo' },
            { title: '문서 사이트 갱신', note: '2사이클 Figma 값으로 바꿈 / 코드 반영 뒤 상태 고치기 남음', status: 'doing' },
          ],
        },
      ],
    },
  ],
  side: {
    id: 'side', label: '보조 작업', sub: '메인 흐름과 병행 · 우선순위 낮음',
    columns: [
      {
        num: 'A', title: 'Patterns', sub: '반복되는 사용 패턴',
        items: [
          { title: 'Feedback 패턴', note: '스낵바 · 모달 · 빈 화면 · 로딩 쓰임 구분', status: 'todo' },
          { title: '반복 화면 패턴', note: '자료 목록, 자료 넣기, 따라 쓰기 · 빈칸 흐름 등', status: 'todo' },
        ],
      },
      {
        num: 'B', title: 'Voice & Writing', sub: '말투와 문구 규칙',
        items: [
          { title: 'Voice & Tone', note: '따닥다운 말투 원칙', status: 'todo' },
          { title: 'Writing', note: '버튼 · 오류 · 안내 문구 규칙', status: 'todo' },
        ],
      },
      {
        num: 'C', title: '문서 · 운영', sub: '시스템을 유지하는 문서',
        items: [
          { title: '용어집', note: 'Primitive, Semantic, 현행 등 정의', status: 'todo' },
          { title: '마이그레이션 가이드', note: '지금 코드 → 2사이클 전환 방법', status: 'todo' },
          { title: '기여 · 운영 절차', note: '제안, 승인, 기록 위치', status: 'todo' },
        ],
      },
    ],
  },
};

function RoadmapIcon({ status }) {
  return <span className="roadmap-icon" data-status={status} aria-hidden="true">{status === 'done' && <Icon name="check" size={12} />}</span>;
}

function RoadmapColumn({ col }) {
  return (
    <section className="roadmap-col" aria-label={col.title}>
      <header className="roadmap-col__head">
        <span className="roadmap-col__num">{col.num}</span>
        <h3 className="roadmap-col__title">{col.title}</h3>
        <span className="roadmap-col__sub">{col.sub}</span>
      </header>
      <ul className="roadmap-col__items">
        {col.items.map((it) => (
          <li key={it.title} className="roadmap-item" data-status={it.status}>
            <RoadmapIcon status={it.status} />
            <span className="roadmap-item__text">
              <span className="roadmap-item__title">{it.title}</span>
              <span className="roadmap-item__note">{it.note}</span>
            </span>
            <span className="visually-hidden">{ROADMAP_STATUSES[it.status]}</span>
          </li>
        ))}
      </ul>
    </section>
  );
}

const RoadmapArrow = () => <span className="roadmap-arrow" aria-hidden="true">→</span>;

function RoadmapStage({ stage, variant }) {
  return (
    <div className="roadmap-stage" data-variant={variant} style={{ '--cols': stage.columns.length }}>
      <div className="roadmap-stage__bar"><strong>{stage.label}</strong><span>{stage.sub}</span></div>
      <div className="roadmap-stage__cols">
        {stage.columns.map((col, i) => (
          <React.Fragment key={col.num}>
            {i > 0 && variant !== 'side' && <RoadmapArrow />}
            <RoadmapColumn col={col} />
          </React.Fragment>
        ))}
      </div>
    </div>
  );
}

function Roadmap() {
  const all = ROADMAP.stages.concat(ROADMAP.side).reduce((a, st) => a.concat(...st.columns.map((c) => c.items)), []);
  const count = (s) => all.filter((i) => i.status === s).length;
  return (
    <>
      <div className="roadmap-legend">
        {Object.keys(ROADMAP_STATUSES).map((k) => (
          <span key={k} className="roadmap-legend__item"><RoadmapIcon status={k} />{ROADMAP_STATUSES[k]}<span className="roadmap-legend__count">{count(k)}</span></span>
        ))}
        <span className="roadmap-legend__meta">기준일 {ROADMAP_DATE}</span>
      </div>
      <div className="roadmap-scroll">
        <div className="roadmap-flow">
          {ROADMAP.stages.map((st, i) => (
            <React.Fragment key={st.id}>
              {i > 0 && <RoadmapArrow />}
              <RoadmapStage stage={st} variant="main" />
            </React.Fragment>
          ))}
        </div>
        <div className="roadmap-flow roadmap-flow--side"><RoadmapStage stage={ROADMAP.side} variant="side" /></div>
      </div>
    </>
  );
}

function Origin() {
  return (
    <>
      <p>리뉴얼을 시작한 2026-12-20에 있던 것이에요. 1사이클 화면을 만들며 쌓은 값이고, Figma 쪽은 2사이클 값으로 바뀌었어요.</p>
      <div className="origin-grid">
        {ORIGIN.map((c) => (
          <section key={c.title} className="origin-card" aria-label={c.title}>
            <h3>{c.title}</h3>
            <span className="origin-card__sub">{c.sub}</span>
            <ul>{c.items.map(([t, n]) => <li key={t}><RoadmapIcon status="done" /><span><b>{t}</b><br />{n}</span></li>)}</ul>
          </section>
        ))}
      </div>
    </>
  );
}

function DocProgress() {
  const ids = TDS.sitemap.order.filter((id) => { const p = TDS.pages[id]; return p.kind !== 'overview' && (p.design || p.code || p.disabled); });
  const tally = (kind) => Object.keys(TDS.statuses[kind]).map((k) => [k, ids.filter((id) => TDS.pages[id][kind] === k).length]).filter(([, n]) => n > 0);
  const bySection = TDS.navigation.map((s) => ({ s, ids: ids.filter((id) => TDS.sitemap.getSectionId(id) === s.id) })).filter((x) => x.ids.length);
  return (
    <>
      <dl>
        <div className="count-row"><dt>디자인 상태</dt>{tally('design').map(([k, n]) => <dd key={k}><StatusBadge kind="design" status={k} /><b>{n}</b></dd>)}</div>
        <div className="count-row"><dt>코드 반영</dt>{tally('code').map(([k, n]) => <dd key={k}><StatusBadge kind="code" status={k} /><b>{n}</b></dd>)}</div>
      </dl>
      <div className="table-wrap">
        <table className="data-table">
          <thead><tr><th>문서</th><th>분류</th><th>디자인 상태</th><th>코드 반영</th></tr></thead>
          <tbody>
            {bySection.map(({ s, ids: list }) => (
              <React.Fragment key={s.id}>
                <tr className="group"><td colSpan={4}>{s.title}<span className="count">{list.length}</span></td></tr>
                {list.map((id) => {
                  const p = TDS.pages[id];
                  const g = TDS.sitemap.getTabGroup(id);
                  const trail = TDS.sitemap.getTrail(id);
                  return (
                    <tr key={id}>
                      <td>{p.disabled ? <span className="muted" title="시작 전">{p.title}</span> : <a className="link" href={'#' + id}>{p.title}</a>}</td>
                      <td className="sub">{g ? g.title : trail.length ? trail[trail.length - 1].title : '—'}</td>
                      <td>{p.disabled ? <span className="muted cap">시작 전</span> : p.design ? <StatusBadge kind="design" status={p.design} /> : '—'} {p.designNote && <span className="muted cap">{p.designNote}</span>}</td>
                      <td>{p.code ? <StatusBadge kind="code" status={p.code} /> : '—'} {p.codeNote && <span className="muted cap">{p.codeNote}</span>}</td>
                    </tr>
                  );
                })}
              </React.Fragment>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

const OPEN_DONE = TDS.openItems.filter((x) => x.status === 'confirmed').map((x) => x.id);
const OPEN_LEFT = TDS.openItems.filter((x) => x.status !== 'confirmed').map((x) => x.id);

TDS.register('progress-board.jsx', 'progress-board', {
  sections: [
    { id: 'roadmap', title: '따닥 디자인 시스템 리뉴얼 로드맵', body: () => <Roadmap /> },
    {
      id: 'cycle2', title: '2사이클에서 바뀐 것',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>무엇</th><th>1사이클</th><th>2사이클</th></tr></thead>
            <tbody>{CYCLE2.map(([n, a, b]) => <tr key={n}><td className="nowrap"><b>{n}</b></td><td className="sub">{a}</td><td>{b}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    { id: 'origin', title: '출발점 · 리뉴얼 전에 있던 것', body: () => <Origin /> },
    { id: 'docs', title: '문서별 진행 상황', body: () => <DocProgress /> },
    {
      id: 'open-items', title: '결정 남은 항목 · ' + OPEN_LEFT.length, description: 'Figma 값에서 바로 보이는 항목이에요. 정하면 상태를 "확정"으로 바꾸고 그 페이지에 결과를 적어요.',
      body: () => (
        <>
          <OpenItemsTable ids={OPEN_LEFT} />
          <h3 className="h3">정한 항목 · {OPEN_DONE.length}</h3>
          <OpenItemsTable ids={OPEN_DONE} />
          <p className="small">DS 번호는 회의록 · 노션에서 부를 때 써요. 다 정한 항목도 지우지 않고 상태만 바꿔요.</p>
        </>
      ),
    },
  ],
});
