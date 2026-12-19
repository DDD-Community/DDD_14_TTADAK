/* Shared Component · EmptyState — 본문이 아직 없는 페이지 */
function EmptyState({ title = '아직 적은 내용이 없어요.', action }) {
  return (
    <div className="empty">
      <Icon name="image" size={28} />
      <p>{title}</p>
      {action}
    </div>
  );
}
