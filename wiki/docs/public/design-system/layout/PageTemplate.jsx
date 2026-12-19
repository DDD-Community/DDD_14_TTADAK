/* Layout · PageTemplate — 모든 문서 페이지가 쓰는 틀
 * 정보(data/pages.js) + 본문(content/pages/*.jsx)을 받아 그려요. 본문이 없으면 빈 상태를 보여 줘요. */
function PageTemplate({ pageId }) {
  const page = TDS.sitemap.getPage(pageId);
  if (page.kind === 'overview') return <OverviewTemplate pageId={pageId} />;
  const sections = TDS.sitemap.getSections(pageId);
  const openItems = TDS.sitemap.getOpenItems(pageId);
  const { prev, next } = TDS.sitemap.getPrevNext(pageId);
  const crumbs = TDS.sitemap.getCrumbs(pageId);
  const tabGroup = TDS.sitemap.getTabGroup(pageId);
  const oneLevel = crumbs.length === 2 && crumbs[0].label === crumbs[1].label;
  const showDesc = (!tabGroup || page.descriptionInTabs || page.tabLabel === 'Overview') && page.description;

  return (
    <article className="doc" data-layout={TDS.sitemap.getLayout(pageId)} aria-labelledby="doc-title">
      <header className="doc__header">
        {!oneLevel && <Breadcrumb items={crumbs} />}
        <div className="doc__title-row">
          <h1 id="doc-title" className="doc__title">{tabGroup ? tabGroup.title : page.title}</h1>
          <PageStatus page={page} />
        </div>
        {tabGroup && <PageTabs group={tabGroup} activeId={pageId} />}
        {showDesc && <p className="doc__description">{page.description}</p>}
        {showDesc && page.meta && <p className="doc__meta">{page.meta}</p>}
      </header>
      <div className="doc__body">
        {sections.length ? <DocSections pageId={pageId} sections={sections} /> : <EmptyState />}
      </div>
      <SitemapInfo page={page} openItems={openItems} />
      <PageNav prev={prev} next={next} />
    </article>
  );
}

/* row 값이 같은 섹션이 이어지면 한 줄에 좌우로 놓아요(좁은 화면은 위아래) */
function DocSections({ pageId, sections }) {
  const rows = [];
  sections.forEach((s) => {
    const last = rows[rows.length - 1];
    if (s.row && last && last.row === s.row) last.items.push(s);
    else rows.push({ row: s.row, items: [s] });
  });
  return rows.map((r) => r.items.length > 1 ? (
    <div key={r.row} className="doc-section-row">{r.items.map((s) => <DocSection key={s.id} pageId={pageId} section={s} />)}</div>
  ) : <DocSection key={r.items[0].id} pageId={pageId} section={r.items[0]} />);
}

/* 섹션: { id, title, body, description?, hideTitle?, row? }
 * 제목 옆 링크 버튼은 #<page-id>--<section-id> 주소를 복사해요. */
function DocSection({ pageId, section }) {
  const body = typeof section.body === 'function' ? section.body() : section.body;
  const domId = sectionDomId(section.id);
  return (
    <section id={domId} className="doc-section" aria-labelledby={domId + '-title'}>
      <div className={'doc-section__head' + (section.hideTitle ? ' visually-hidden' : '')}>
        <h2 id={domId + '-title'} className="doc-section__title">{section.title}</h2>
        {!section.hideTitle && <SectionLink pageId={pageId} sectionId={section.id} title={section.title} />}
        {section.description && <p className="doc-section__description">{section.description}</p>}
      </div>
      {body != null && <div className="prose">{body}</div>}
    </section>
  );
}

function SectionLink({ pageId, sectionId, title }) {
  const [done, setDone] = React.useState(false);
  const copy = () => {
    const url = location.href.split('#')[0] + '#' + pageId + SECTION_SEP + sectionId;
    const ok = () => { setDone(true); setTimeout(() => setDone(false), 1500); };
    if (navigator.clipboard) navigator.clipboard.writeText(url).then(ok, () => {});
    history.replaceState(null, '', '#' + pageId + SECTION_SEP + sectionId);
  };
  return (
    <button type="button" className="section-link" aria-label={title + ' 주소 복사'} title={done ? '복사했어요' : '주소 복사'} onClick={copy}>
      <Icon name={done ? 'check' : 'link'} size={16} />
    </button>
  );
}

function NotFound() {
  const first = TDS.sitemap.getPage(TDS.sitemap.order[0]);
  return (
    <article className="doc" data-layout="doc">
      <header className="doc__header">
        <h1 className="doc__title">페이지를 찾지 못했어요</h1>
        <p className="doc__description">주소가 바뀌었거나 사이트맵에 없는 페이지예요. 위쪽 탭이나 왼쪽 메뉴에서 찾아 주세요.</p>
      </header>
      <div className="doc__body"><EmptyState title="이 주소에 이어진 문서가 없어요." action={<a className="link" href={'#' + first.id}>{first.title}</a>} /></div>
    </article>
  );
}
