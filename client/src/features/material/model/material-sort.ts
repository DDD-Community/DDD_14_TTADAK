import { MaterialSort } from '@/shared/api/generated/model';

/** 서버 기본값과 같다. URL에는 기본값을 쓰지 않는다. */
export const DEFAULT_MATERIAL_SORT: MaterialSort = MaterialSort.RECENTLY_STUDIED;

export const MATERIAL_SORT_OPTIONS: { value: MaterialSort; label: string }[] = [
  { value: MaterialSort.RECENTLY_STUDIED, label: '최근 학습 순' },
  { value: MaterialSort.RECENTLY_ADDED, label: '최근 추가 순' },
  { value: MaterialSort.TITLE, label: '이름 순' },
];

const isMaterialSort = (value: unknown): value is MaterialSort =>
  Object.values<unknown>(MaterialSort).includes(value);

/** URL 등 밖에서 온 값을 정렬 값으로 바꾼다. 모르는 값은 기본값이다. */
export const parseMaterialSort = (value: unknown): MaterialSort =>
  isMaterialSort(value) ? value : DEFAULT_MATERIAL_SORT;
