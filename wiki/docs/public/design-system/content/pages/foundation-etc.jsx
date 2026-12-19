/* Foundations · Layout / Motion (Icon은 icon.jsx) */
TDS.register('foundation-etc.jsx', 'layout', {
  sections: [
    {
      id: 'frame', title: '화면 틀',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>항목</th><th>값</th><th>메모</th></tr></thead>
            <tbody>{TDS.layout.frame.map((f) => <tr key={f.name}><td><b>{f.name}</b></td><td>{f.value}</td><td className="sub">{f.note || ''}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'buttons', title: '버튼 크기',
      description: '글자는 Caption/16 SemiBold, 너비는 글자 길이에 맞춰요',
      body: () => (
        <>
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th>크기</th><th>견본</th><th className="num">높이</th><th className="num">좌우 여백</th><th>쓰는 곳</th></tr></thead>
              <tbody>
                {TDS.layout.buttons.map((b) => (
                  <tr key={b.size}>
                    <td><b>{b.size}</b></td>
                    <td><span style={{ display: 'inline-flex', alignItems: 'center', height: b.h, padding: '0 ' + b.px + 'px', borderRadius: 16, border: '1.5px solid #D9D9D9', fontWeight: 600, fontSize: 16 }}>버튼</span></td>
                    <td className="num">{b.h}</td>
                    <td className="num">{b.px}</td>
                    <td className="sub">{b.where}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="small">text 종류는 좌우 여백이 12예요. 1사이클은 데스크톱 웹만 내고, 모바일 웹은 최종 사이클에 같은 코드로 낼 예정이라 폭은 max-w-*로 잡아요.</p>
        </>
      ),
    },
  ],
});

TDS.register('foundation-etc.jsx', 'motion', {
  sections: [
    {
      id: 'tokens', title: '애니메이션 · ' + TDS.motion.length,
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>코드</th><th>값</th><th>Figma</th><th>쓰는 곳</th></tr></thead>
            <tbody>{TDS.motion.map((m) => <tr key={m.code}><td className="nowrap"><Tok>{m.code}</Tok></td><td className="sub">{m.value}</td><td className="sub">{m.figma}</td><td className="sub">{m.use}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'reduce', title: '움직임 줄이기',
      body: () => <p>운영체제에서 움직임 줄이기를 켜면(prefers-reduced-motion) 모두 멈춰요(motion-reduce:animate-none). 한 번만 움직이는 애니메이션은 끝 모습이 원래 모습이라 멈춰도 내용이 보여요.</p>,
    },
  ],
});
