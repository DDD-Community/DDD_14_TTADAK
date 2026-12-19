/* Shared Component · Breadcrumb — items: [{ label, href?, current? }] */
function Breadcrumb({ items }) {
  return (
    <nav className="breadcrumb" aria-label="현재 위치">
      <ol>
        {items.map((item, i) => (
          <li key={i}>
            {item.current ? <span aria-current="page">{item.label}</span> : item.href ? <a href={item.href}>{item.label}</a> : <span>{item.label}</span>}
          </li>
        ))}
      </ol>
    </nav>
  );
}
