/* 진행 상태 패널 — 원본과 같은 두 칸(반영 상태 → / 남은 결정 ?)
 * 리뉴얼 v1을 반영한 것이 없으면 applied 를 비워 두고, 지금 값은 출발점 초안이라고 안내해요.
 * open: [['디자인 결정' | '화면에서 확인' | '코드 반영', '무엇을 · 어떤 선택지로'], ...] */
const PROGRESS_DATE = '2026-12-20';

function ProgressPanel({ applied = [], open = [] }) {
  return (
    <div className="panel panel-grid progress-panel">
      <section aria-label="반영 상태">
        <h3>반영 상태</h3>
        {applied.length ? (
          <ul className="marks">{applied.map((t) => <li key={t} className="done">{t}</li>)}</ul>
        ) : (
          <p className="progress-panel__empty">리뉴얼 v1에서 반영한 것은 아직 없어요. 지금 값은 <a className="link" href="#progress-board--origin">출발점 초안</a>이에요.</p>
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
