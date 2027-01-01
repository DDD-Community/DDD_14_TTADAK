/* 진행 상태 패널 — 두 칸(반영 상태 → / 남은 결정 ?)
 * applied: 2사이클 Figma에서 정해져 이 페이지에 옮긴 것. 비우면 "아직 없어요"라고 안내해요.
 * open: [['디자인 결정' | '화면에서 확인' | '코드 반영', '무엇을 · 어떤 선택지로'], ...] */
const PROGRESS_DATE = '2027-01-02';

function ProgressPanel({ applied = [], open = [] }) {
  return (
    <div className="panel panel-grid progress-panel">
      <section aria-label="반영 상태">
        <h3>반영 상태</h3>
        {applied.length ? (
          <ul className="marks">{applied.map((t) => <li key={t} className="done">{t}</li>)}</ul>
        ) : (
          <p className="progress-panel__empty">2사이클 Figma에서 정해진 것은 아직 없어요.</p>
        )}
      </section>
      <section aria-label="남은 결정">
        <h3>남은 결정</h3>
        <ul className="marks">
          {open.map(([tag, text]) => <li key={text} className="open"><span className="progress-panel__tag">{tag}</span>{text}</li>)}
        </ul>
      </section>
    </div>
  );
}

/* 섹션 하나로 쓰기: sections 배열에 그대로 넣어요 */
function progressSection(open, applied) {
  return { id: 'status', title: '진행 상태 · ' + PROGRESS_DATE, body: () => <ProgressPanel open={open} applied={applied} /> };
}
