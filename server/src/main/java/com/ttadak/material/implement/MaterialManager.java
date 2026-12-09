package com.ttadak.material.implement;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.InputType;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.MaterialExtractedEvent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.entity.EntityStatus;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class MaterialManager {

    // 만든 지 3분이 지나도 글을 뽑는 중이면 멈춘 것으로 본다 (LOG-208 실패)
    private static final Duration EXTRACTION_TIME_LIMIT = Duration.ofMinutes(3);

    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final ApplicationEventPublisher eventPublisher;

    /** 올린 파일에 파일 이름의 자연 정렬 순서로 순번을 매겨, 글을 뽑는 중인 자료로 저장한다 (LOG-104 파일 순서). */
    @Transactional
    public Material upload(Long memberId, String title, List<MaterialFile> files) {
        List<MaterialFile> orderedFiles = FileNameOrder.sort(files);
        List<SourceFile> sourceFiles = IntStream.range(0, orderedFiles.size())
            .mapToObj(index -> toSourceFile(index + 1, orderedFiles.get(index)))
            .toList();

        Material material = materialRepository.save(Material.upload(memberId, title, InputType.FILE, sourceFiles));

        log.info("[MaterialManager] 자료 올리기 - materialId={}, memberId={}", material.getId(), memberId);

        return material;
    }

    /** 원문을 저장하면 원문 저장 이벤트를 낸다. 글을 뽑는 사이에 삭제된 자료면 결과를 무시한다. */
    @Transactional
    public void completeExtraction(Long materialId, List<FileText> content) {
        Optional<Material> found = materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE);
        if (found.isEmpty()) {
            logDeleted(materialId);
            return;
        }

        Material material = found.get();
        Optional<MaterialContent> materialContent = material.completeExtraction(content);
        materialContent.ifPresent(this::saveContent);

        log.info(
            "[MaterialManager] 글 뽑기 마침 - materialId={}, processingStatus={}",
            materialId,
            material.getProcessingStatus()
        );
    }

    /** 글을 뽑는 사이에 삭제된 자료면 결과를 무시한다. */
    @Transactional
    public void failExtraction(Long materialId, FailureReason failureReason) {
        Optional<Material> found = materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE);
        if (found.isEmpty()) {
            logDeleted(materialId);
            return;
        }

        Material material = found.get();
        material.failExtraction(failureReason);

        logFailed(material, failureReason);
    }

    /** 순번의 원본 파일을 글 뽑기 실패로 표시해 저장한다 (R-MAT-9). 글을 뽑는 사이에 삭제된 자료면 결과를 무시한다. */
    @Transactional
    public void failExtraction(Long materialId, FailureReason failureReason, int failedFileSeq) {
        Optional<Material> found = materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE);
        if (found.isEmpty()) {
            logDeleted(materialId);
            return;
        }

        Material material = found.get();
        material.failExtraction(failureReason, failedFileSeq);

        logFailed(material, failureReason);
    }

    /** 만든 지 3분이 지났는데 아직 글을 뽑는 중인 자료를 글 뽑기 실패로 바꾼다 (LOG-208 실패). */
    @Transactional
    public void failStuckExtractions(LocalDateTime now) {
        List<Material> stuckMaterials = materialRepository.findAllByProcessingStatusAndCreatedAtBeforeAndStatus(
            ProcessingStatus.EXTRACTING,
            now.minus(EXTRACTION_TIME_LIMIT),
            EntityStatus.ACTIVE
        );
        stuckMaterials.forEach(material -> material.failExtraction(FailureReason.EXTRACTION_FAILED));

        if (!stuckMaterials.isEmpty()) {
            log.info(
                "[MaterialManager] 멈춘 글 뽑기 정리 - materialIds={}",
                stuckMaterials.stream().map(Material::getId).toList()
            );
        }
    }

    private void saveContent(MaterialContent materialContent) {
        materialContentRepository.save(materialContent);
        eventPublisher.publishEvent(new MaterialExtractedEvent(materialContent.getMaterialId()));
    }

    private SourceFile toSourceFile(int sequence, MaterialFile file) {
        return new SourceFile(sequence, file.fileName(), file.format(), null, false);
    }

    private void logFailed(Material material, FailureReason failureReason) {
        log.info(
            "[MaterialManager] 글 뽑기 실패 - materialId={}, failureReason={}, processingStatus={}",
            material.getId(),
            failureReason,
            material.getProcessingStatus()
        );
    }

    private void logDeleted(Long materialId) {
        log.info("[MaterialManager] 삭제된 자료의 글 뽑기 결과 무시 - materialId={}", materialId);
    }

}
