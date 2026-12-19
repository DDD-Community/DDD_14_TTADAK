/* Shared Component · TableOfContents — 지금 문서의 섹션 목차(오른쪽)
 * 섹션 주소: #<page-id>--<section-id> (예: #color-semantic--brand) */
const SECTION_SEP = '--';
const sectionDomId = (id) => 'sec-' + id;
function parseSectionHash(raw) {
  const i = raw.indexOf(SECTION_SEP);
  if (i <= 0) return { pageId: raw, sectionId: null };
  return { pageId: raw.slice(0, i), sectionId: raw.slice(i + SECTION_SEP.length) || null };
}

function useActiveSection(domIds) {
  const [active, setActive] = React.useState(domIds[0]);
  const key = domIds.join('|');
  React.useEffect(() => {
    setActive(domIds[0]);
    if (!domIds.length || !('IntersectionObserver' in window)) return undefined;
    const io = new IntersectionObserver(
      (entries) => {
        const seen = entries.filter((e) => e.isIntersecting).sort((a, b) => a.boundingClientRect.top - b.boundingClientRect.top);
        if (seen[0]) setActive(seen[0].target.id);
      },
      { rootMargin: '-72px 0px -65% 0px' }
    );
    domIds.forEach((id) => { const el = document.getElementById(id); if (el) io.observe(el); });
    return () => io.disconnect();
  }, [key]);
  return active;
}

function TableOfContents({ sections }) {
  const domIds = sections.map((s) => sectionDomId(s.id));
  const active = useActiveSection(domIds);
  const go = (domId) => {
    const el = document.getElementById(domId);
    if (!el) return;
    const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    el.scrollIntoView({ behavior: reduce ? 'auto' : 'smooth', block: 'start' });
  };
  return (
    <aside className="toc" aria-label="이 페이지에서">
      <p className="toc__title">On this page</p>
      <ul>
        {sections.map((s) => {
          const domId = sectionDomId(s.id);
          return (
            <li key={s.id}>
              <button type="button" className="toc__link" aria-current={active === domId ? 'true' : undefined} onClick={() => go(domId)}>{s.title}</button>
            </li>
          );
        })}
      </ul>
    </aside>
  );
}
