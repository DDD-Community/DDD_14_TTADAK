/* Foundations · Typography · Overview / Type Scale */
TDS.register('typography.jsx', 'typography', {
  sections: [
    {
      id: 'rules', title: '규칙',
      body: () => (
        <RuleCards rules={[
          {
            visual: <span style={{ fontSize: 28, fontWeight: 700 }}>가 Aa 123</span>,
            label: '검토 필요 · 글꼴', title: 'Pretendard Variable 하나',
            items: ['모든 글자에 Pretendard Variable을 써요. 코드는 pretendard npm 패키지(dynamic subset)예요', '자간은 0이에요(Figma 값 ±0.01%는 화면에서 차이가 없어요)'],
          },
          {
            visual: <div style={{ display: 'flex', gap: 16, fontSize: 22 }}><span style={{ fontWeight: 500 }}>가</span><span style={{ fontWeight: 600 }}>가</span><span style={{ fontWeight: 700 }}>가</span></div>,
            label: '검토 필요 · 굵기', title: 'Medium · SemiBold · Bold',
            items: ['굵기는 500 · 600 · 700 세 가지예요. Regular는 스타일에 없어요', '코드는 크기 토큰과 굵기(font-*)를 따로 써요'],
          },
          {
            visual: <div style={{ fontSize: 15, lineHeight: 1.6, width: 220, borderTop: '1px dashed #d6d8dc', borderBottom: '1px dashed #d6d8dc' }}>행간 160%로 두 줄을 쓰면<br />이만큼 떨어져요</div>,
            label: '검토 필요 · 행간', title: '행간 160%',
            items: ['모든 스타일이 160%예요', 'Caption/18 Bold와 18 Bold만 180%예요(DS-06에서 맞출지 정해요)'],
          },
          {
            visual: <span style={{ fontSize: 20, fontWeight: 700 }}>Caption<span className="muted">/</span>16 SemiBold</span>,
            label: '검토 필요 · 이름', title: '역할/크기 굵기',
            items: ['역할: Heading · Title · Body · Caption', '어느 화면 요소에 어떤 스타일을 쓰는지는 아직 정하지 않았어요'],
          },
        ]} />
      ),
    },
    {
      id: 'cleanup', title: '정리할 스타일',
      description: 'DS-06',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>스타일</th><th>지금</th><th>정할 것</th></tr></thead>
            <tbody>{TDS.typeIssues.map((t) => <tr key={t.name}><td><b>{t.name}</b></td><td className="sub">{t.now}</td><td className="sub">{t.decide}</td></tr>)}</tbody>
          </table>
        </div>
      ),
    },
    {
      id: 'status', title: '진행 상태 · 2026-12-20',
      body: () => (
        <div className="panel panel-grid">
          <div>
            <h3>반영 상태</h3>
            <ul className="marks">
              <li className="done">Figma: 텍스트 스타일 22개, 모두 Pretendard Variable</li>
              <li className="done">코드: 크기 토큰 11개(text-heading-48 ~ text-caption-12)</li>
            </ul>
          </div>
          <div>
            <h3>남은 결정</h3>
            <ul className="marks">
              <li className="open">[DS-06] 겹치거나 이름과 다른 스타일 3개, 행간이 다른 짝 1개</li>
              <li className="open">스타일마다 쓰는 화면 요소</li>
            </ul>
          </div>
        </div>
      ),
    },
  ],
});

const TYPE_ROLES = ['Heading', 'Body', 'Title', 'Caption'];
TDS.register('typography.jsx', 'type-scale', {
  sections: [
    {
      id: 'scale', title: 'Type Scale · ' + TDS.typeStyles.length,
      description: '정리할 3개(중복 · 묶음 없음)는 Overview 탭에 따로 적었어요',
      body: () => (
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>스타일</th><th>견본</th><th className="num">크기</th><th className="num">굵기</th><th className="num">행간</th><th>코드</th></tr></thead>
            <tbody>
              {TYPE_ROLES.map((role) => {
                const list = TDS.typeStyles.filter((t) => t.name.startsWith(role + '/'));
                return (
                  <React.Fragment key={role}>
                    <tr className="group"><td colSpan={6}>{role}<span className="count">{list.length}</span></td></tr>
                    {list.map((t) => (
                      <tr key={t.name}>
                        <td className="nowrap"><b>{t.name}</b></td>
                        <td><span style={{ fontSize: t.size, fontWeight: t.weight, lineHeight: t.lh / 100, textDecoration: t.underline ? 'underline' : 'none', whiteSpace: 'nowrap' }}>{t.sample}</span></td>
                        <td className="num">{t.size}</td>
                        <td className="num">{t.weight}</td>
                        <td className="num">{t.lh}%</td>
                        <td><Tok>{t.code}</Tok></td>
                      </tr>
                    ))}
                  </React.Fragment>
                );
              })}
            </tbody>
          </table>
        </div>
      ),
    },
  ],
});
