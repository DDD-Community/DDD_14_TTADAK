# Client 디자인: 타이포

글꼴과 글자 크기 토큰이다. 기준과 토큰을 바꾸는 법은 [client-design-system](client-design-system.md).

## 글꼴

- Pretendard Variable(`font-sans`, 기본값). `pretendard` npm 패키지의 dynamic-subset으로 불러온다([ADR 0006](../adr/0006-design-tokens-and-font.md)).
- 굵기는 Figma 글자 스타일에 있는 세 가지만 쓴다: `font-bold`(700), `font-semibold`(600), `font-medium`(500).
- 자간은 0이다. Figma 스타일의 자간 값은 ±0.01%라 화면에서 차이가 없다.

## 글자 크기

토큰 이름은 Figma 글자 스타일 이름과 크기를 따른다(`Heading/48 Bold` → `text-heading-48 font-bold`). 굵기는 토큰에 넣지 않고 `font-*`로 따로 쓴다.

| 토큰                      | 클래스                  | 크기 | 줄 높이 | Figma 글자 스타일                   | 쓰임            |
| ------------------------- | ----------------------- | ---- | ------- | ----------------------------------- | --------------- |
| `--text-heading-48`       | `text-heading-48`       | 48   | 1.6     | Heading/48 Bold                     | 페이지 제목     |
| `--text-heading-40`       | `text-heading-40`       | 40   | 1.6     | Heading/40 Bold                     | 페이지 제목     |
| `--text-heading-36`       | `text-heading-36`       | 36   | 1.6     | Heading/36 Bold                     | 페이지 제목     |
| `--text-heading-32`       | `text-heading-32`       | 32   | 1.6     | Heading/32 Bold                     | 페이지 제목     |
| `--text-transcription-28` | `text-transcription-28` | 28   | 1.6     | Body/Transcription 28 Bold · Medium | 필사 원문       |
| `--text-body-24`          | `text-body-24`          | 24   | 1.6     | Body/24 Bold · Medium               | 카드 본문       |
| `--text-title-20`         | `text-title-20`         | 20   | 1.6     | Title/20 Bold · Medium              | 소제목          |
| `--text-caption-18`       | `text-caption-18`       | 18   | 1.8     | Caption/18 Bold                     | 강조 캡션       |
| `--text-caption-16`       | `text-caption-16`       | 16   | 1.6     | Caption/16 SemiBold · Medium        | 캡션, 버튼 글자 |
| `--text-caption-14`       | `text-caption-14`       | 14   | 1.6     | Caption/14 SemiBold · Medium        | 캡션            |
| `--text-caption-12`       | `text-caption-12`       | 12   | 1.6     | Caption/12 SemiBold · Medium        | 캡션            |

- 밑줄 스타일(`Body/24 Bold Underline`, `Caption/18 Bold Underline`)은 같은 토큰에 `underline`을 더한다. `Caption/18 Bold Underline`은 줄 높이가 1.6이라 `leading-[1.6]`도 더한다. 토큰만 쓴다는 기준의 예외이고, `cn()`에서는 `text-caption-18` 뒤에 써야 지워지지 않는다.
