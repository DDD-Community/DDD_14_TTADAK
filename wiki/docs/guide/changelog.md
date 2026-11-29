---
title: "갱신 기록"
# 기록은 changes/ 폴더의 파일에서 오므로 이 파일의 마지막 수정 시각은 뜻이 없어 숨긴다.
lastUpdated: false
---

<script setup>
import { data as rows } from './changelog.data'
</script>

<table class="changelog">
  <thead>
    <tr><th>날짜</th><th>바뀐 내용</th></tr>
  </thead>
  <tbody>
    <tr v-for="r in rows" :key="r.key">
      <td class="changelog-date">{{ r.date }}</td>
      <td v-html="r.html"></td>
    </tr>
  </tbody>
</table>
