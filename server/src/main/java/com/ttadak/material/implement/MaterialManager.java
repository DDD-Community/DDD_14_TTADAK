package com.ttadak.material.implement;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.MaterialDeletedEvent;
import com.ttadak.material.domain.MaterialExtractedEvent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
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

    // 만든 지 3분이 지나도 글을 뽑는 중이면 멈춘 것으로 본다
    private static final Duration EXTRACTION_TIME_LIMIT = Duration.ofMinutes(3);

    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final ApplicationEventPublisher eventPublisher;

    /** 올린 파일에 파일 이름의 자연 정렬 순서로 순번을 매겨, 글을 뽑는 중인 자료로 저장한다. */
    @Transactional
    public Material upload(Long memberId, String title, List<MaterialFile> files) {
        List<MaterialFile> orderedFiles = FileNameSorter.sort(files);
        List<SourceFile> sourceFiles = IntStream.range(0, orderedFiles.size())
            .mapToObj(index -> toSourceFile(index + 1, orderedFiles.get(index)))
            .toList();

        Material material = materialRepository.save(Material.upload(memberId, title, sourceFiles));

        log.info("[MaterialManager] 자료 올리기 - materialId={}, memberId={}", material.getId(), memberId);

        return material;
    }

    /**
     * 붙여넣은 글을 NFC로 맞추고 {@link TextCleaner}로 정리해 원본 파일 순번이 없는 파일별 글 하나로 만들고, 자료와 자료 본문을 한 트랜잭션에서 저장한 뒤
     * 원문 저장 이벤트를 낸다.
     */
    @Transactional
    public Material paste(Long memberId, String title, String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFC);
        String cleaned = TextCleaner.clean(normalized);
        FileText content = new FileText(null, cleaned);
        Material material = materialRepository.save(Material.paste(memberId, title, content));

        MaterialContent materialContent = material.completeExtraction(List.of(content))
            .orElseThrow(
                () -> new CustomException(
                    ErrorCode.DEFAULT_INTERNAL_ERROR,
                    "붙여넣은 자료의 자료 본문 없음 - materialId=" + material.getId()
                )
            );
        materialContentRepository.save(materialContent);
        eventPublisher.publishEvent(new MaterialExtractedEvent(material.getId()));

        log.info("[MaterialManager] 자료 붙여넣기 - materialId={}, memberId={}", material.getId(), memberId);

        return material;
    }

    /** 같은 자료의 확정이나 다시 나누기와 겹쳐도 서로의 변경을 지우지 않게, 자료를 잠가 읽어 차례로 처리한다. */
    @Transactional
    public Material rename(Long memberId, Long materialId, String title) {
        Material material = materialRepository
            .findWithLockByIdAndMemberIdAndStatus(materialId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));

        material.rename(title);

        log.info("[MaterialManager] 자료 이름 바꾸기 - materialId={}, memberId={}", materialId, memberId);

        return material;
    }

    /** 원문을 저장하면 원문 저장 이벤트를 낸다. 글을 뽑는 사이에 삭제된 자료면 결과를 무시한다. */
    @Transactional
    public void completeExtraction(Long materialId, List<FileText> content) {
        applyToActiveMaterial(materialId, material -> {
            material.completeExtraction(content).ifPresent(materialContent -> {
                materialContentRepository.save(materialContent);
                eventPublisher.publishEvent(new MaterialExtractedEvent(materialContent.getMaterialId()));
            });

            log.info(
                "[MaterialManager] 글 뽑기 마침 - materialId={}, processingStatus={}",
                materialId,
                material.getProcessingStatus()
            );
        });
    }

    /** 글을 뽑는 사이에 삭제된 자료면 결과를 무시한다. */
    @Transactional
    public void failExtraction(Long materialId, FailureReason failureReason) {
        applyToActiveMaterial(materialId, material -> {
            material.failExtraction(failureReason);
            logExtractionFailed(material, failureReason);
        });
    }

    /** 순번의 원본 파일을 글 뽑기 실패로 표시해 저장한다 (R-MAT-9). 글을 뽑는 사이에 삭제된 자료면 결과를 무시한다. */
    @Transactional
    public void failExtractionOnFile(Long materialId, FailureReason failureReason, int failedFileSeq) {
        applyToActiveMaterial(materialId, material -> {
            material.failExtractionOnFile(failureReason, failedFileSeq);
            logExtractionFailed(material, failureReason);
        });
    }

    /** 만든 지 3분이 지났는데 아직 글을 뽑는 중인 자료를 글 뽑기 실패로 바꾼다. */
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

    /**
     * 처리 상태와 관계없이 자료와 자료 본문을 삭제 상태로 바꾸고 삭제 이벤트를 낸다 (HOM-05 삭제). 같은 자료의 확정, 다시 나누기와 차례로 처리하려고 자료를 잠가 읽는다. 회원의 자료가
     * 아니면 `DEFAULT_NOT_FOUND`다.
     */
    @Transactional
    public void delete(Long memberId, Long materialId, LocalDateTime now) {
        Material material = materialRepository
            .findWithLockByIdAndMemberIdAndStatus(materialId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));

        material.delete(now);
        materialContentRepository.softDeleteByMaterialIdAndStatus(materialId, EntityStatus.ACTIVE, now);
        eventPublisher.publishEvent(new MaterialDeletedEvent(materialId, now));

        log.info("[MaterialManager] 자료 삭제 - materialId={}, memberId={}", materialId, memberId);
    }

    private SourceFile toSourceFile(int sequence, MaterialFile file) {
        return new SourceFile(sequence, file.fileName(), file.format());
    }

    /** 삭제되지 않은 자료에만 글 뽑기 결과를 반영한다. 글을 뽑는 사이에 삭제된 자료면 결과를 무시한다. */
    private void applyToActiveMaterial(Long materialId, Consumer<Material> action) {
        materialRepository.findByIdAndStatus(materialId, EntityStatus.ACTIVE)
            .ifPresentOrElse(
                action,
                () -> log.info("[MaterialManager] 삭제된 자료의 글 뽑기 결과 무시 - materialId={}", materialId)
            );
    }

    private void logExtractionFailed(Material material, FailureReason failureReason) {
        log.info(
            "[MaterialManager] 글 뽑기 실패 - materialId={}, failureReason={}, processingStatus={}",
            material.getId(),
            failureReason,
            material.getProcessingStatus()
        );
    }

}
