package com.ttadak.material.application;

import com.ttadak.material.domain.Material;
import com.ttadak.material.implement.MaterialReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MaterialService {

    private final MaterialReader materialReader;

    public Material findStatus(Long memberId, Long materialId) {
        return materialReader.findOfMember(memberId, materialId);
    }

}
