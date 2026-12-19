/* Shared Component · Icon — 사이트 틀에 쓰는 선 아이콘 몇 개 (20×20 격자, 선 1.6) */
const ICON_PATHS = {
  menu: <path d="M3.5 6h13M3.5 10h13M3.5 14h13" />,
  close: <path d="M5 5l10 10M15 5L5 15" />,
  chevronRight: <path d="M8 5l5 5-5 5" />,
  chevronLeft: <path d="M12 5l-5 5 5 5" />,
  link: <><path d="M8.5 11.5a3 3 0 004.2 0l2.3-2.3a3 3 0 00-4.2-4.2l-.8.8" /><path d="M11.5 8.5a3 3 0 00-4.2 0L5 10.8A3 3 0 009.2 15l.8-.8" /></>,
  image: <><rect x="3" y="4" width="14" height="12" rx="2" /><circle cx="7.5" cy="8.5" r="1.3" /><path d="M3.5 14l4-3.5 3 2.5 2.5-2 3.5 3" /></>,
  check: <path d="M5 10.5l3.2 3L15 6.5" />,
  external: <><path d="M11 4h5v5" /><path d="M16 4l-7 7" /><path d="M14 11.5V16H4V6h4.5" /></>,
  copy: <><rect x="7" y="7" width="9" height="9" rx="1.5" /><path d="M13 7V5.5A1.5 1.5 0 0011.5 4h-6A1.5 1.5 0 004 5.5v6A1.5 1.5 0 005.5 13H7" /></>,
};

function Icon({ name, size = 20, className }) {
  return (
    <svg
      width={size} height={size} viewBox="0 0 20 20" fill="none" stroke="currentColor"
      strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round"
      className={className} aria-hidden="true" focusable="false"
    >
      {ICON_PATHS[name] || null}
    </svg>
  );
}
