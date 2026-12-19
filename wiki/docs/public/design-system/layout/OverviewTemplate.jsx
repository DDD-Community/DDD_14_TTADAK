/* Layout · OverviewTemplate — 섹션 첫 화면(kind: 'overview'). 제목 · 설명 · 카드 목록
 * 카드는 data/navigation.js 에서 만들어요(TDS.sitemap.getOverviewBlocks). */
function OverviewTemplate({ pageId }) {
  const page = TDS.sitemap.getPage(pageId);
  const blocks = TDS.sitemap.getOverviewBlocks(TDS.sitemap.getSectionId(pageId));
  const { prev, next } = TDS.sitemap.getPrevNext(pageId);
  return (
    <article className="doc" data-layout={TDS.sitemap.getLayout(pageId)} aria-labelledby="doc-title">
      <header className="doc__header">
        <h1 id="doc-title" className="doc__title doc__title--overview">{page.title}</h1>
        {page.description && <p className="doc__description">{page.description}</p>}
      </header>
      <div className="doc__body">
        {blocks.map((b) => b.title ? (
          <section key={b.id} className="overview-group" aria-labelledby={'group-' + b.id}>
            <h2 id={'group-' + b.id} className="overview-group__title">{b.title}<span className="overview-group__count">{b.pages.length}</span></h2>
            <CardGrid pages={b.pages} />
          </section>
        ) : (
          <div key={b.id} className="overview-group"><CardGrid pages={b.pages} /></div>
        ))}
      </div>
      <PageNav prev={prev} next={next} />
    </article>
  );
}
