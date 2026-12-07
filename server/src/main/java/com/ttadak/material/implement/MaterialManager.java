package com.ttadak.material.implement;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialName;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class MaterialManager {

    private final MaterialRepository materialRepository;

    /**
     * 올린 파일을 자연 정렬 순서로 담아 자료를 뽑는 중 상태로 저장한다. 이름이 없으면 정렬한 파일의 이름으로 만든다.
     */
    @Transactional
    public Material upload(Long memberId, String title, List<MaterialFile> files) {
        List<MaterialFile> orderedFiles = FileNameOrder.sort(files);
        MaterialName name = title == null
            ? MaterialName.fromFileNames(orderedFiles.stream().map(MaterialFile::fileName).toList())
            : new MaterialName(title);
        List<SourceFile> sourceFiles = IntStream.range(0, orderedFiles.size())
            .mapToObj(index -> toSourceFile(index + 1, orderedFiles.get(index)))
            .toList();

        Material material = materialRepository.save(Material.upload(memberId, name, sourceFiles));

        log.info("[MaterialManager] 자료 올리기 - materialId={}, memberId={}", material.getId(), memberId);

        return material;
    }

    @Transactional
    public void completeExtraction(Long materialId, int characterCount) {
        Material material = materialRepository.findById(materialId).orElseThrow();
        material.completeExtraction(characterCount);

        log.info(
            "[MaterialManager] 뽑기 마침 - materialId={}, characterCount={}, processingStatus={}",
            materialId,
            characterCount,
            material.getProcessingStatus()
        );
    }

    @Transactional
    public void fail(Long materialId, FailureReason failureReason) {
        Material material = materialRepository.findById(materialId).orElseThrow();
        material.fail(failureReason);

        log.info("[MaterialManager] 뽑기 실패 - materialId={}, failureReason={}", materialId, failureReason);
    }

    /** 올린 지 뽑기 시간 한도가 지났는데 아직 뽑는 중인 자료를 뽑기 실패로 바꾼다 (LOG-208 실패). */
    @Transactional
    public void failStuckExtractions(LocalDateTime now) {
        List<Material> stuckMaterials = materialRepository.findAllByProcessingStatusAndCreatedAtBefore(
            ProcessingStatus.EXTRACTING,
            now.minus(Material.EXTRACTION_TIME_LIMIT)
        );
        stuckMaterials.forEach(material -> material.fail(FailureReason.EXTRACTION_FAILED));

        if (!stuckMaterials.isEmpty()) {
            log.info(
                "[MaterialManager] 멈춘 뽑기 정리 - materialIds={}",
                stuckMaterials.stream().map(Material::getId).toList()
            );
        }
    }

    @Transactional(readOnly = true)
    public Material find(Long materialId, Long memberId) {
        return materialRepository.findByIdAndMemberIdAndStatus(materialId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

    private SourceFile toSourceFile(int seq, MaterialFile file) {
        return SourceFile.of(seq, file.fileName(), FileFormat.TXT, file.size());
    }

}
