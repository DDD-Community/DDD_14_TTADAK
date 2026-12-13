package com.ttadak.material.application;

import com.ttadak.material.application.dto.FindMaterialPage;
import com.ttadak.material.application.dto.MaterialCards;
import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewPastedMaterial;
import com.ttadak.material.application.dto.RenameMaterial;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialCard;
import com.ttadak.material.implement.FileValidator;
import com.ttadak.material.implement.MaterialExtractor;
import com.ttadak.material.implement.MaterialFile;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.material.implement.MaterialReader;
import com.ttadak.material.implement.MaterialSlice;
import com.ttadak.section.implement.SectionReader;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MaterialService {

    private final FileValidator fileValidator;
    private final MaterialManager materialManager;
    private final MaterialExtractor materialExtractor;
    private final MaterialReader materialReader;
    private final SectionReader sectionReader;

    /** 자료를 글을 뽑는 중으로 저장하고 바로 돌려준다. 글 뽑기는 응답 뒤에 따로 실행한다. */
    public Material upload(NewMaterial newMaterial, Long memberId) {
        List<MaterialFile> files = newMaterial.toMaterialFiles();
        fileValidator.validateFiles(files);

        Material material = materialManager.upload(memberId, newMaterial.title(), files);
        materialExtractor.extract(material.getId(), files);

        return material;
    }

    /** 붙여넣은 글은 글 뽑기를 건너뛰어, 자료를 같은 요청에서 회차를 나누는 중으로 저장해 돌려준다. */
    public Material paste(NewPastedMaterial newPastedMaterial, Long memberId) {
        Material material = materialManager.paste(memberId, newPastedMaterial.title(), newPastedMaterial.text());

        return material;
    }

    public Material rename(Long memberId, RenameMaterial renameMaterial) {
        return materialManager.rename(memberId, renameMaterial.materialId(), renameMaterial.title());
    }

    public Material findStatus(Long memberId, Long materialId) {
        return materialReader.find(memberId, materialId);
    }

    public MaterialCards findMaterials(Long memberId, FindMaterialPage findMaterialPage) {
        MaterialSlice materialSlice = materialReader.findAll(
            memberId,
            findMaterialPage.sort(),
            findMaterialPage.offsetLimit()
        );

        List<MaterialCard> cards = sectionReader.findCards(materialSlice.materials());

        return MaterialCards.of(cards, materialSlice.hasNext());
    }

}
