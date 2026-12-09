package com.ttadak.material.application;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.domain.Material;
import com.ttadak.material.implement.FileValidator;
import com.ttadak.material.implement.MaterialExtractor;
import com.ttadak.material.implement.MaterialFile;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.material.implement.MaterialReader;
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

    public Material findStatus(Long memberId, Long materialId) {
        return materialReader.findOfMember(memberId, materialId);
    }

}
