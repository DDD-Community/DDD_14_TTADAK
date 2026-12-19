/* =============================================================
 * 사이트맵 계산: data/navigation.js 를 읽어 페이지 차례·섹션·탭 그룹·경로를 만들어요.
 * 화면 코드는 이 파일의 함수만 써요(TDS.sitemap.*).
 * ============================================================= */
window.TDS = window.TDS || {};

TDS.sitemap = (function () {
  const nav = TDS.navigation;
  const pages = TDS.pages;
  const order = [];
  const sectionOf = {};
  const tabGroupOf = {};
  const parentsOf = {};

  function walk(node, section, parents) {
    if (typeof node === 'string') {
      if (!pages[node]) return;
      order.push(node);
      sectionOf[node] = section.id;
      parentsOf[node] = parents;
      return;
    }
    if (node.display === 'tabs') {
      const ids = [node.page].concat(node.children || []);
      const group = {
        id: node.id,
        title: node.title,
        tabs: ids.filter((id) => pages[id]).map((id) => ({ id, label: pages[id].tabLabel || pages[id].title })),
      };
      ids.forEach((id) => {
        if (!pages[id]) return;
        tabGroupOf[id] = group;
        order.push(id);
        sectionOf[id] = section.id;
        parentsOf[id] = parents;
      });
      return;
    }
    const next = parents.concat([{ id: node.id, title: node.title }]);
    (node.children || []).forEach((child) => walk(child, section, next));
  }
  nav.forEach((section) => section.children.forEach((child) => walk(child, section, [])));

  const sections = {};
  nav.forEach((s) => (sections[s.id] = s));
  const firstPageOf = (sectionId) => order.find((id) => sectionOf[id] === sectionId);

  function pagesUnder(node) {
    if (typeof node === 'string') return pages[node] ? [node] : [];
    if (node.display === 'tabs') return [node.page];
    return (node.children || []).reduce((acc, c) => acc.concat(pagesUnder(c)), []);
  }
  function cardOf(id) {
    const g = tabGroupOf[id];
    return g ? Object.assign({}, pages[id], { id, title: g.title }) : Object.assign({ id }, pages[id]);
  }

  return {
    order,
    topSections: nav.map((s) => ({ id: s.id, title: s.title, firstPageId: firstPageOf(s.id) })),
    resolveId: (raw) => (pages[raw] ? raw : null),
    getPage: (id) => (pages[id] ? Object.assign({ id }, pages[id]) : null),
    getSectionId: (id) => sectionOf[id] || null,
    getSection: (sid) => sections[sid] || null,
    hasSidebar: (id) => (sections[sectionOf[id]] || {}).sidebar !== false,
    getLayout: (id) => (sections[sectionOf[id]] || {}).layout || 'doc',
    getTabGroup: (id) => tabGroupOf[id] || null,
    getTrail: (id) => parentsOf[id] || [],
    getGroupOfPage: (id) => {
      const p = parentsOf[id] || [];
      return p.length ? p[p.length - 1].id : null;
    },
    getSections: (id) => ((TDS.content || {})[id] || {}).sections || [],
    getOpenItems: (id) => (TDS.openItems || []).filter((o) => o.page === id),
    getCrumbs(id) {
      const section = sections[sectionOf[id]];
      const page = pages[id];
      const group = tabGroupOf[id];
      const crumbs = [{ label: section.title, href: '#' + firstPageOf(section.id) }];
      (parentsOf[id] || []).forEach((p) => crumbs.push({ label: p.title }));
      crumbs.push({ label: group ? group.title : page.navLabel || page.title, current: true });
      return crumbs;
    },
    getPrevNext(id) {
      const list = order.filter((x) => !pages[x].disabled);
      const i = list.indexOf(id);
      const item = (x) => (x ? { id: x, title: pages[x].title } : null);
      return { prev: item(list[i - 1]), next: item(list[i + 1]) };
    },
    /* Overview 카드 묶음: flat 이면 한 묶음, groups 면 사이드바 묶음마다 */
    getOverviewBlocks(sectionId) {
      const section = sections[sectionId];
      const isCard = (id) => pages[id] && pages[id].kind !== 'overview';
      if (section.overviewGrouping !== 'groups') {
        const ids = section.children.reduce((acc, c) => acc.concat(pagesUnder(c)), []).filter(isCard);
        return [{ id: sectionId, title: null, pages: ids.map(cardOf) }];
      }
      const blocks = [];
      const loose = [];
      section.children.forEach((c) => {
        if (typeof c === 'string' || c.display === 'tabs') loose.push(...pagesUnder(c));
        else blocks.push({ id: c.id, title: c.title, pages: pagesUnder(c).filter(isCard).map(cardOf) });
      });
      const top = loose.filter(isCard);
      return (top.length ? [{ id: sectionId + '-top', title: null, pages: top.map(cardOf) }] : []).concat(blocks);
    },
  };
})();
