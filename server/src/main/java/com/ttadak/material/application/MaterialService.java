package com.ttadak.material.application;

import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.implement.FileValidator;
import com.ttadak.material.implement.MaterialExtractor;
import com.ttadak.material.implement.MaterialFile;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MaterialService {

    private final FileValidator fileValidator;
    private final MaterialManager materialManager;
    private final MaterialExtractor materialExtractor;

    /**
     * 뽑기는 따로 실행해 기다리지 않는다. 자료는 뽑는 중 상태로 돌아간다. 뽑기 실행기가 가득 차 맡기지 못하면, 저장한 자료를 뽑기 실패로 남기고 업로드를
     * 거절한다.
     */
    public Material upload(NewMaterial newMaterial, Long memberId) {
        List<MaterialFile> files = newMaterial.toMaterialFiles();
        fileValidator.validateFiles(files);
        fileValidator.validateSignatures(files);

        Material material = materialManager.upload(memberId, newMaterial.title(), files);
        try {
            materialExtractor.extract(material.getId(), files);
        } catch (TaskRejectedException ex) {
            materialManager.fail(material.getId(), FailureReason.EXTRACTION_FAILED);
            throw new CustomException(ErrorCode.MATERIAL_UPLOAD_BUSY);
        }

        return material;
    }

    public Material findMaterial(Long materialId, Long memberId) {
        return materialManager.find(materialId, memberId);
    }

}
