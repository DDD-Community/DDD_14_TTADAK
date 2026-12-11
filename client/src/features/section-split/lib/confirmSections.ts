import { sectionTitle, visibleKeywords } from '@/features/section-split/lib/format';
import type { ConfirmSection, GetDraft200 } from '@/shared/api/generated/model';

/**
 * 확정 요청의 회차 목록. 배열 순서가 회차 순서라 sectionOrder로 정렬하고 sectionOrder는 보내지 않는다.
 * 화면에 보인 그대로(빈 제목은 "n회차") 보낸다(openapi `confirmMaterial`).
 */
export const toConfirmSections = ({ sections = [] }: GetDraft200): ConfirmSection[] =>
  sections
    .toSorted((a, b) => (a.sectionOrder ?? 0) - (b.sectionOrder ?? 0))
    .map((section) => ({
      title: sectionTitle(section),
      keywords: visibleKeywords(section.keywords),
      content: section.content ?? '',
    }));
