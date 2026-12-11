package com.ttadak.material.implement;

import com.ttadak.material.domain.Material;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.page.OffsetLimit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class MaterialReader {

    private final MaterialRepository materialRepository;

    public Material find(Long memberId, Long materialId) {
        return materialRepository.findByIdAndMemberIdAndStatus(materialId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

    public Material findDraft(Long memberId, Long materialId) {
        Material material = find(memberId, materialId);
        if (!material.isDraft()) {
            throw new CustomException(ErrorCode.MATERIAL_DRAFT_NOT_READY);
        }

        return material;
    }

    public Material findConfirmed(Long memberId, Long materialId) {
        Material material = find(memberId, materialId);
        if (!material.isConfirmed()) {
            throw new CustomException(ErrorCode.MATERIAL_NOT_CONFIRMED);
        }

        return material;
    }

    /** 글 뽑기를 마친 자료만 찾는다. FAILED인 자료는 회차 나누기에 실패한 자료만 찾는다 (HOM-12 글 뽑기 중·실패 카드). */
    public MaterialSlice findAll(Long memberId, MaterialSort sort, OffsetLimit offsetLimit) {
        Slice<Material> slice = materialRepository.findAll(memberId, offsetLimit.toPageable(), sort.orders());

        return new MaterialSlice(slice.getContent(), slice.hasNext());
    }

}
