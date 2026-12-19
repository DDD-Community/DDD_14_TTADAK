/* Shared Component · PageNav — 이전/다음 페이지 */
function PageNav({ prev, next }) {
  return (
    <nav className="page-nav" aria-label="이전·다음 페이지">
      {prev && (
        <a className="page-nav__link" href={'#' + prev.id}>
          <span className="page-nav__label"><Icon name="chevronLeft" size={14} />Previous</span>
          <span className="page-nav__title">{prev.title}</span>
        </a>
      )}
      {next && (
        <a className="page-nav__link page-nav__link--next" href={'#' + next.id}>
          <span className="page-nav__label">Next<Icon name="chevronRight" size={14} /></span>
          <span className="page-nav__title">{next.title}</span>
        </a>
      )}
    </nav>
  );
}
