---
title: "갱신 기록"
description: "위키에서 바뀐 것을 날짜마다 모았어요. 최근 기록이 맨 위에 와요."
# 기록은 changes/ 폴더의 파일에서 오므로 이 파일의 마지막 수정 시각은 뜻이 없어 숨긴다.
lastUpdated: false
---

<script setup>
import { data as days } from './changelog.data'
const total = days.reduce((n, d) => n + d.items.length, 0)
</script>

## 한눈에 보기 {#summary}

<p>{{ days.at(-1)?.date }}부터 기록 {{ total }}개예요. 마지막 갱신은 {{ days[0]?.date }}이고, 그날 기록이 {{ days[0]?.items.length }}개예요.</p>

<div class="tbl"><table class="changelog-index">
  <thead><tr><th>날짜</th><th style="text-align:right">기록</th></tr></thead>
  <tbody>
    <tr v-for="d in days" :key="d.id">
      <td><a :href="`#${d.id}`">{{ d.date }}</a></td>
      <td style="text-align:right">{{ d.items.length }}개</td>
    </tr>
  </tbody>
</table></div>

<template v-for="d in days" :key="d.id">
  <h2 :id="d.id" class="day">{{ d.date }}</h2>
  <ul class="changelog-day">
    <li v-for="it in d.items" :id="it.id" :key="it.id" v-html="it.html"></li>
  </ul>
</template>

## 참고 {#ref}

기록을 더하는 방법과 알림이에요.

- 기록 더하기: 위키를 고치는 PR마다 `docs/guide/changes/`에 파일 하나(`YYYY-MM-DD-짧은-이름.md`, 바뀐 내용 한 줄)를 더해요. 자세한 방법은 [위키 README](https://github.com/DDD-Community/DDD_14_TTADAK/blob/main/wiki/README.md)에 있어요.
- 알림: main에 들어와 배포가 끝나면 새 기록 한 줄씩 디스코드 기획-위키 채널에 알려요.
- 2026-11-29까지의 기록은 옛 위키 그대로 옮겨 두었어요. 그때 이름(타닥, 비즈니스 로직 등)이 남아 있어요.
