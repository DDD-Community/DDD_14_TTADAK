/* Layout · Header — 사이트 전환(따닥 위키 | 따닥 디자인 시스템) · 섹션 탭 · 메뉴 버튼(좁은 화면)
 * 섹션 탭은 data/navigation.js 의 최상위 섹션에서 만들어요.
 * 따닥 위키 링크는 같은 저장소의 위키 첫 화면이에요(../ = /DDD_14_TTADAK/). */
const WIKI_HOME = '../policy/how-to-read';

function useScrolled(threshold = 4) {
  const [scrolled, setScrolled] = React.useState(false);
  React.useEffect(() => {
    const on = () => setScrolled(window.scrollY > threshold);
    on();
    window.addEventListener('scroll', on, { passive: true });
    return () => window.removeEventListener('scroll', on);
  }, []);
  return scrolled;
}

function Header({ activeId, drawerOpen, onOpenDrawer }) {
  const scrolled = useScrolled();
  const activeSection = TDS.sitemap.getSectionId(activeId);
  return (
    <header className={'site-header' + (scrolled ? ' is-scrolled' : '')}>
      <div className="site-header__inner">
        <nav className="brand" aria-label="사이트 전환">
          <a className="brand__item" href={WIKI_HOME}>따닥 위키</a>
          <span className="brand__sep" aria-hidden="true">|</span>
          <a className="brand__item" href={'#' + TDS.sitemap.order[0]} aria-current="page">따닥 디자인 시스템</a>
        </nav>

        <nav className="section-tabs" aria-label="섹션">
          {TDS.sitemap.topSections.map((s) => (
            <a key={s.id} className="section-tab" href={'#' + s.firstPageId} aria-current={s.id === activeSection ? 'true' : undefined}>{s.title}</a>
          ))}
        </nav>

        <div className="site-header__utils">
          <button type="button" className="icon-btn site-header__menu" aria-label="메뉴 열기" aria-expanded={drawerOpen} aria-controls="site-sidebar" onClick={onOpenDrawer}>
            <Icon name="menu" size={18} />
          </button>
        </div>
      </div>
    </header>
  );
}
