/* Shared Component · SitemapInfo — 페이지 아래 접힌 줄. 주소·값의 출처·이 페이지에 걸린 정할 항목 */
function SitemapInfo({ page, openItems }) {
  return (
    <details className="fold sitemap-info">
      <summary><span className="fold__title">사이트맵 정보</span><span className="fold__meta">고치는 사람 참고용</span></summary>
      <div className="fold__body">
        <dl>
          <dt>주소</dt><dd><code className="tok">#{page.id}</code></dd>
          {page.origin && (<><dt>값의 출처</dt><dd>{page.origin}</dd></>)}
          <dt>본문 파일</dt><dd><code className="tok">{'content/pages/' + (TDS.contentFile[page.id] || '–')}</code></dd>
          {openItems.length > 0 && (
            <>
              <dt>정할 항목</dt>
              <dd>{openItems.map((o) => o.id + ' ' + o.title).join(' · ')}</dd>
            </>
          )}
        </dl>
      </div>
    </details>
  );
}
