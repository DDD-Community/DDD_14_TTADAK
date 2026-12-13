/** 따라 쓰기 빠르기(LOG-1101). 서버 `EstimatedMinutes`와 같은 값이다. */
const CHARS_PER_MINUTE = 100;

/**
 * 예상 시간(분, LOG-1102·1104). 글자 수 ÷ 100을 한 번 반올림한다. 60분 미만은 1분, 10시간 미만은 10분,
 * 그 밖에는 60분 단위이고 1분보다 작으면 1분이다. 서버 `EstimatedMinutes`와 같은 식이라
 * 화면에서 회차를 고쳐도 확정한 뒤 서버가 계산한 값과 같다.
 */
export const estimateMinutes = (charCount: number) => {
  const unit = charCount < 60 * CHARS_PER_MINUTE ? 1 : charCount < 600 * CHARS_PER_MINUTE ? 10 : 60;
  const perUnit = CHARS_PER_MINUTE * unit;
  return Math.max(Math.floor((charCount + perUnit / 2) / perUnit) * unit, 1);
};

/** "약 n분". 1시간이 넘으면 "약 1시간 30분", 딱 떨어지면 "약 2시간". */
export const formatMinutes = (minutes: number) => {
  if (minutes < 60) return `약 ${minutes}분`;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  return rest === 0 ? `약 ${hours}시간` : `약 ${hours}시간 ${rest}분`;
};
