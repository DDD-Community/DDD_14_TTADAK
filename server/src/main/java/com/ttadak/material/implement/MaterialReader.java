package com.ttadak.material.implement;

import com.ttadak.material.domain.Material;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class MaterialReader {

    private final MaterialRepository materialRepository;

    public Material findOfMember(Long memberId, Long materialId) {
        return materialRepository.findByIdAndMemberIdAndStatus(materialId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

}
