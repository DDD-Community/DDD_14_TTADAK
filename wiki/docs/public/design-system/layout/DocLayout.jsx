/* Layout · DocLayout — 사이드바 / 본문 / 목차 3단
 * 1200 이상 3단 · 961–1199 목차 숨김 · 960 이하 사이드바가 서랍으로 바뀜
 * reserveToc: 목차가 없어도 오른쪽 칸을 비워 둬요(문서 페이지끼리 본문 폭·위치를 맞춤). */
function DocLayout({ sidebar, toc, hasSidebar = true, reserveToc = false, drawerOpen, onCloseDrawer, children }) {
  return (
    <div className={'shell' + (toc || reserveToc ? ' has-toc' : '') + (hasSidebar ? '' : ' no-sidebar')}>
      {sidebar}
      {drawerOpen && <div className="drawer-backdrop" aria-hidden="true" onClick={onCloseDrawer} />}
      <main id="main" className="main" tabIndex={-1}>{children}</main>
      {toc || (reserveToc ? <div aria-hidden="true" /> : null)}
    </div>
  );
}
