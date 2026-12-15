/** 예상 시간 표시. "약 n분". 1시간이 넘으면 "약 1시간 30분", 딱 떨어지면 "약 2시간". */
export const formatMinutes = (minutes: number) => {
  if (minutes < 60) return `약 ${minutes}분`;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  return rest === 0 ? `약 ${hours}시간` : `약 ${hours}시간 ${rest}분`;
};
