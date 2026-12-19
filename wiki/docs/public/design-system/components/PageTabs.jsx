/* Shared Component · PageTabs — 탭 그룹 페이지(예: Color → Overview · Semantic · Palette · Usage)
 * 탭마다 주소(#page-id)가 따로 있어서 링크로 만들어요. */
function PageTabs({ group, activeId }) {
  const ref = React.useRef(null);
  React.useEffect(() => {
    const list = ref.current;
    const cur = list && list.querySelector('[aria-current="page"]');
    if (!cur) return;
    const over = cur.offsetLeft + cur.offsetWidth - (list.scrollLeft + list.clientWidth);
    if (over > 0) list.scrollLeft += over;
    else if (cur.offsetLeft < list.scrollLeft) list.scrollLeft = cur.offsetLeft;
  }, [activeId]);
  return (
    <nav ref={ref} className="page-tabs" aria-label={group.title + ' 탭'}>
      {group.tabs.map((t) => (
        <a key={t.id} className="page-tab" href={'#' + t.id} aria-current={t.id === activeId ? 'page' : undefined}>{t.label}</a>
      ))}
    </nav>
  );
}
