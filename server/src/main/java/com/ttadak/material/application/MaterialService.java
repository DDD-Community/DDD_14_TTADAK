package com.ttadak.material.application;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewPastedMaterial;
import com.ttadak.material.application.dto.RenameMaterial;
import com.ttadak.material.domain.Material;
import com.ttadak.material.implement.FileValidator;
import com.ttadak.material.implement.MaterialExtractor;
import com.ttadak.material.implement.MaterialFile;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.material.implement.MaterialReader;
import java.time.LocalDateTime;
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

    /** 자료를 글을 뽑는 중으로 저장하고 바로 돌려준다. 글 뽑기는 응답 뒤에 따로 실행한다. */
    public Material upload(NewMaterial newMaterial, Long memberId) {
        List<MaterialFile> files = newMaterial.toMaterialFiles();
        fileValidator.validateFiles(files);

        Material material = materialManager.upload(memberId, newMaterial.title(), files);
        materialExtractor.extract(material.getId(), files);

        return material;
    }

    /** 붙여넣은 글은 글 뽑기를 건너뛰어, 자료를 같은 요청에서 회차를 나누는 중으로 저장해 돌려준다 (LOG-105 붙여넣기). */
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

    /** 자료와 그 자료에 딸린 기록이 같은 지운 시각을 갖도록 시각 하나를 넘긴다. */
    public void delete(Long memberId, Long materialId) {
        LocalDateTime now = LocalDateTime.now();

        materialManager.delete(memberId, materialId, now);
    }

}
