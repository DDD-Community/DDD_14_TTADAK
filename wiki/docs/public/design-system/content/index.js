/* 본문 등록. content/pages/*.jsx 가 TDS.register('파일 이름', 'page-id', { sections: [...] })로 본문을 넣어요. */
window.TDS = window.TDS || {};
TDS.content = {};
TDS.contentFile = {};
TDS.register = function (file, id, def) {
  TDS.content[id] = def;
  TDS.contentFile[id] = file;
};
