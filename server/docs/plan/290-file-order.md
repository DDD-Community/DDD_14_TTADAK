# Plan: 여러 파일의 순서를 화면과 맞추고 전각 숫자 파일 이름의 오류 고치기

- 상태: 승인
- spec: `docs/spec/290-file-order.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `build.gradle.kts`에 `com.ibm.icu:icu4j:79.1`을 더한다 | 전체 검사 |
| 2 | `FileNameSorter`의 직접 만든 조각 비교를 지우고 ICU의 한국어 `Collator`로 정렬한다 | AC-1~AC-6 (`FileNameSorterTest`) |

## 구조
- 새 클래스는 없다. `FileNameSorter.sort`를 부르는 곳(`MaterialManager.upload`, `MaterialExtractor.extract`)은 바뀌지 않는다.
- `Collator` 설정: `ULocale.KOREAN`, 세기 `PRIMARY`, 숫자 비교(`setNumericCollation(true)`). 화면의 `Intl.Collator('ko', { numeric: true, sensitivity: 'base' })`와 같은 설정이다.
- `Collator` 하나를 `freeze()`해 상수로 함께 쓴다. `freeze()`하지 않은 `Collator`는 여러 스레드가 함께 쓰지 못한다.
- 앞뒤를 가리지 않는 이름은 `sorted`가 요청의 순서를 그대로 둔다. 길이로 다시 가리지 않는다.
