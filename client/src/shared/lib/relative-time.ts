import { intlFormatDistance } from 'date-fns';

const ONE_MINUTE = 60_000;

/**
 * "2시간 전", "어제", "지난주"처럼 지금과의 차이를 쓴다. 단위는 date-fns(Intl.RelativeTimeFormat)가 고르고,
 * 날짜가 바뀌면 시간 차이가 작아도 "어제"가 된다(로컬 달력 기준).
 * 1분 미만과 미래 시각(시계 오차)은 "방금"으로 쓴다. date-fns는 "3초 전"으로 쓴다.
 */
export const formatRelativeTime = (date: Date | string | number, now: Date = new Date()) => {
  const target = new Date(date);
  if (now.getTime() - target.getTime() < ONE_MINUTE) return '방금';
  return intlFormatDistance(target, now, { locale: 'ko', numeric: 'auto' });
};

/** 넣은 시각. "3일 전에 넣음", "어제 넣음" */
export const formatAddedAt = (date: Date | string | number, now: Date = new Date()) => {
  const relative = formatRelativeTime(date, now);
  return relative.endsWith('전') ? `${relative}에 넣음` : `${relative} 넣음`;
};
