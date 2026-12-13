package com.ttadak.section.implement;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialCard;
import com.ttadak.material.implement.MaterialReader;
import com.ttadak.material.infrastructure.DraftSectionCount;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.section.domain.Sections;
import com.ttadak.section.infrastructure.MaterialSectionTotal;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SectionReader {

    private final SectionRepository sectionRepository;
    private final MaterialContentRepository materialContentRepository;
    private final MaterialReader materialReader;

    /** 회원의 삭제되지 않은 자료에 있는 삭제되지 않은 회차를 찾는다. */
    public Section find(Long memberId, Long sectionId) {
        Section section = sectionRepository.findByIdAndStatus(sectionId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
        materialReader.find(memberId, section.getMaterialId());

        return section;
    }

    public Sections findAll(Long materialId) {
        List<SectionSummary> sections = sectionRepository.findAllByMaterialIdAndStatusOrderBySectionOrder(
            materialId,
            EntityStatus.ACTIVE
        );

        return new Sections(sections);
    }

    /**
     * 자료들의 회차 합계와 초안인 자료들의 초안의 회차 수를 한 번씩 읽어 받은 자료의 차례대로 자료 카드를 만든다. 확정하지 않았고 초안도 아닌 자료의 회차 수는 0이다.
     * 학습 기록이 있는 자료의 id에 든 자료의 카드는 학습을 시작한 것이다.
     */
    public List<MaterialCard> findCards(List<Material> materials, Set<Long> startedMaterialIds) {
        List<Long> materialIds = materials.stream()
            .map(Material::getId)
            .toList();
        List<MaterialSectionTotal> totals = sectionRepository.findTotalsByMaterialIdInAndStatus(
            materialIds,
            EntityStatus.ACTIVE
        );
        Map<Long, MaterialSectionTotal> totalByMaterialId = totals.stream()
            .collect(Collectors.toMap(MaterialSectionTotal::materialId, Function.identity()));
        Map<Long, Integer> draftSectionCountByMaterialId = findDraftSectionCounts(materials);

        return materials.stream()
            .map(
                material -> toCard(
                    material,
                    totalByMaterialId,
                    draftSectionCountByMaterialId,
                    startedMaterialIds.contains(material.getId())
                )
            )
            .toList();
    }

    private Map<Long, Integer> findDraftSectionCounts(List<Material> materials) {
        List<Long> draftMaterialIds = materials.stream()
            .filter(Material::isDraft)
            .map(Material::getId)
            .toList();
        if (draftMaterialIds.isEmpty()) {
            return Map.of();
        }

        List<DraftSectionCount> counts = materialContentRepository.findDraftSectionCountsByMaterialIdInAndStatus(
            draftMaterialIds,
            EntityStatus.ACTIVE
        );

        return counts.stream()
            .collect(Collectors.toMap(DraftSectionCount::materialId, DraftSectionCount::sectionCount));
    }

    private static MaterialCard toCard(
        Material material,
        Map<Long, MaterialSectionTotal> totalByMaterialId,
        Map<Long, Integer> draftSectionCountByMaterialId,
        boolean studyStarted
    ) {
        if (material.isDraft()) {
            int draftSectionCount = draftSectionCountByMaterialId.get(material.getId());
            return new MaterialCard(material, draftSectionCount, 0, studyStarted);
        }

        MaterialSectionTotal total = totalByMaterialId.get(material.getId());
        if (total == null) {
            return new MaterialCard(material, 0, 0, studyStarted);
        }

        return new MaterialCard(
            material,
            total.sectionCount().intValue(),
            total.characterCount().intValue(),
            studyStarted
        );
    }

}
