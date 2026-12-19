/* =============================================================
 * App — 주소(#) 라우팅과 틀 조립
 * 주소: #<page-id> (예: #color) · #<page-id>--<section-id> (그 섹션으로 스크롤)
 * ============================================================= */
const SITE_TITLE = '따닥 디자인 시스템';

function readRoute() {
  /* 옛 위키 주소에서 넘어오면 #color-semantic#s2 처럼 해시가 둘일 수 있어 첫 것만 봐요 */
  const raw = decodeURIComponent(location.hash.replace(/^#/, '')).split('#')[0];
  if (TDS.sitemap.resolveId(raw)) return { pageId: raw, sectionId: null };
  const p = parseSectionHash(raw);
  return { pageId: TDS.sitemap.resolveId(p.pageId) || (raw ? null : TDS.sitemap.order[0]), sectionId: p.sectionId };
}

function useRoute() {
  const [route, setRoute] = React.useState(() => Object.assign(readRoute(), { seq: 0 }));
  React.useEffect(() => {
    const on = () => setRoute((prev) => Object.assign(readRoute(), { seq: prev.seq + 1 }));
    window.addEventListener('hashchange', on);
    return () => window.removeEventListener('hashchange', on);
  }, []);
  return route;
}

function scrollToSection(sectionId, smooth) {
  const el = document.getElementById(sectionDomId(sectionId));
  if (!el) return false;
  const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  el.scrollIntoView({ behavior: smooth && !reduce ? 'smooth' : 'auto', block: 'start' });
  return true;
}

/* 탭만 바꿀 때 탭이 머리 뒤로 숨어 있으면 머리 바로 아래로 올려요 */
function keepTabsInView() {
  const tabs = document.querySelector('.page-tabs');
  const header = document.querySelector('.site-header');
  if (!tabs) return;
  const off = tabs.getBoundingClientRect().top - (header ? header.offsetHeight : 0) - 16;
  if (off < 0) window.scrollBy(0, off);
}

function App() {
  const route = useRoute();
  const pageId = route.pageId;
  const [drawerOpen, setDrawerOpen] = React.useState(false);
  const page = pageId ? TDS.sitemap.getPage(pageId) : null;
  const sections = page ? TDS.sitemap.getSections(pageId) : [];
  const reserveToc = Boolean(page) && page.kind !== 'overview' && TDS.sitemap.getLayout(pageId) !== 'overview';

  const prevRef = React.useRef(null);
  React.useEffect(() => {
    const prevGroup = prevRef.current && TDS.sitemap.getTabGroup(prevRef.current);
    const group = pageId && TDS.sitemap.getTabGroup(pageId);
    prevRef.current = pageId;
    if (route.sectionId) {
      const sid = route.sectionId;
      requestAnimationFrame(() => { if (!scrollToSection(sid, false)) window.scrollTo(0, 0); });
    } else if (prevGroup && group && prevGroup.id === group.id) keepTabsInView();
    else window.scrollTo(0, 0);
    setDrawerOpen(false);
    document.title = page ? page.title + ' · ' + SITE_TITLE : SITE_TITLE;
  }, [pageId]);

  const pageRef = React.useRef(pageId);
  React.useEffect(() => {
    const same = pageRef.current === pageId;
    pageRef.current = pageId;
    if (route.seq > 0 && same && route.sectionId) scrollToSection(route.sectionId, true);
  }, [route.seq]);

  React.useEffect(() => {
    document.body.classList.toggle('is-locked', drawerOpen);
    if (!drawerOpen) return undefined;
    const onKey = (e) => { if (e.key === 'Escape') setDrawerOpen(false); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [drawerOpen]);

  return (
    <>
      <button type="button" className="skip-link" onClick={() => { const m = document.getElementById('main'); if (m) m.focus(); }}>본문으로 건너뛰기</button>
      <Header activeId={pageId} drawerOpen={drawerOpen} onOpenDrawer={() => setDrawerOpen(true)} />
      <DocLayout
        drawerOpen={drawerOpen}
        onCloseDrawer={() => setDrawerOpen(false)}
        sidebar={<Sidebar activeId={pageId} open={drawerOpen} onClose={() => setDrawerOpen(false)} />}
        hasSidebar={page ? TDS.sitemap.hasSidebar(pageId) : true}
        reserveToc={reserveToc}
        toc={sections.length > 0 && page.toc !== false ? <TableOfContents sections={sections} /> : null}
      >
        {page ? <PageTemplate key={pageId} pageId={pageId} /> : <NotFound />}
      </DocLayout>
    </>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<App />);
