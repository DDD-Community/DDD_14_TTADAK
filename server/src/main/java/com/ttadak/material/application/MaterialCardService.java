package com.ttadak.material.application;

import com.ttadak.material.application.dto.FindMaterialPage;
import com.ttadak.material.application.dto.MaterialCards;
import com.ttadak.material.domain.MaterialCard;
import com.ttadak.material.implement.MaterialReader;
import com.ttadak.material.implement.MaterialSlice;
import com.ttadak.section.implement.SectionReader;
import com.ttadak.study.implement.StudyReader;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MaterialCardService {

    private final MaterialReader materialReader;
    private final SectionReader sectionReader;
    private final StudyReader studyReader;

    public MaterialCards findMaterials(Long memberId, FindMaterialPage findMaterialPage) {
        MaterialSlice materialSlice = materialReader.findAll(
            memberId,
            findMaterialPage.sort(),
            findMaterialPage.offsetLimit()
        );
        if (materialSlice.isEmpty()) {
            return MaterialCards.of(List.of(), materialSlice.hasNext());
        }

        Set<Long> startedMaterialIds = studyReader.findStartedMaterialIds(materialSlice.materialIds());
        List<MaterialCard> cards = sectionReader.findCards(materialSlice.materials(), startedMaterialIds);

        return MaterialCards.of(cards, materialSlice.hasNext());
    }

}
