/* Layout · Sidebar — 지금 섹션의 문서만 그려요. 섹션은 머리 탭(넓은 화면)이나 서랍 위 전환 버튼(좁은 화면)으로 바꿔요.
 * - 묶음(Actions 등)은 접고 펼 수 있어요. 기본은 펼침이고, 지금 페이지가 든 묶음은 자동으로 펼쳐요.
 * - 탭 그룹(Color 등)은 링크 하나로만 보여요. 하위 문서는 페이지 안의 탭이에요.
 * - 접은 묶음은 이 브라우저에만 기억해요. */
const NAV_FOLD_KEY = 'tds:nav-collapsed';
function readFolded() {
  try { return JSON.parse(localStorage.getItem(NAV_FOLD_KEY)) || {}; } catch (e) { return {}; }
}

function Sidebar({ activeId, open, onClose }) {
  const activeSectionId = TDS.sitemap.getSectionId(activeId) || TDS.navigation[0].id;
  const trail = TDS.sitemap.getTrail(activeId);
  const [viewId, setViewId] = React.useState(activeSectionId);
  React.useEffect(() => setViewId(activeSectionId), [activeSectionId, open]);
  const section = TDS.sitemap.getSection(viewId) || TDS.navigation[0];

  const [folded, setFolded] = React.useState(() => {
    const saved = readFolded();
    trail.forEach((n) => delete saved[n.id]);
    return saved;
  });
  React.useEffect(() => {
    setFolded((prev) => {
      const hidden = trail.filter((n) => prev[n.id]);
      if (!hidden.length) return prev;
      const next = Object.assign({}, prev);
      hidden.forEach((n) => delete next[n.id]);
      return next;
    });
  }, [activeId]);
  React.useEffect(() => {
    try { localStorage.setItem(NAV_FOLD_KEY, JSON.stringify(folded)); } catch (e) { /* 저장 못 하는 환경 */ }
  }, [folded]);
  const toggle = (id) => setFolded((prev) => {
    const next = Object.assign({}, prev);
    if (next[id]) delete next[id]; else next[id] = true;
    return next;
  });

  return (
    <aside id="site-sidebar" className={'sidebar' + (open ? ' is-open' : '')} aria-label={section.title + ' 문서'}>
      <div className="sidebar__head">
        <span>메뉴</span>
        <button type="button" className="icon-btn" aria-label="메뉴 닫기" onClick={onClose}><Icon name="close" size={18} /></button>
      </div>
      <div className="sidebar__sections" role="group" aria-label="섹션">
        {TDS.navigation.map((s) => (
          <button key={s.id} type="button" className="sidebar__section-btn" aria-pressed={s.id === section.id} onClick={() => setViewId(s.id)}>{s.title}</button>
        ))}
      </div>
      <nav onClick={(e) => { if (e.target.closest('a')) onClose(); }}>
        <ul className="nav">
          {section.children.map((c) => <NavNode key={typeof c === 'string' ? c : c.id} node={c} activeId={activeId} folded={folded} onToggle={toggle} />)}
        </ul>
      </nav>
    </aside>
  );
}

function NavNode({ node, activeId, folded, onToggle }) {
  if (typeof node === 'string') {
    const page = TDS.pages[node];
    if (!page) return null;
    if (page.disabled) return <li><span className="nav-link nav-link--disabled" aria-disabled="true" title="아직 없음">{page.navLabel || page.title}</span></li>;
    return <li><a className="nav-link" href={'#' + node} aria-current={node === activeId ? 'page' : undefined}>{page.navLabel || page.title}</a></li>;
  }
  if (node.display === 'tabs') {
    const g = TDS.sitemap.getTabGroup(activeId);
    return <li><a className="nav-link" href={'#' + node.page} aria-current={g && g.id === node.id ? 'page' : undefined}>{node.title}</a></li>;
  }
  const isOpen = !folded[node.id];
  const listId = 'nav-' + node.id;
  return (
    <li className="nav-group">
      <button type="button" className="nav-group__toggle" aria-expanded={isOpen} aria-controls={listId} onClick={() => onToggle(node.id)}>
        <span>{node.title}</span>
        <Icon name="chevronRight" size={14} className="chevron" />
      </button>
      <ul id={listId} hidden={!isOpen}>
        {node.children.map((c) => <NavNode key={typeof c === 'string' ? c : c.id} node={c} activeId={activeId} folded={folded} onToggle={onToggle} />)}
      </ul>
    </li>
  );
}
