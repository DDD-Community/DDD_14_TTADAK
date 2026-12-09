package com.ttadak.material.presentation;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.domain.Material;
import com.ttadak.material.presentation.dto.MaterialStatusResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/materials")
@RequiredArgsConstructor
@RestController
class MaterialController extends MaterialControllerDocs {

    private final MaterialService materialService;

    @Override
    @GetMapping("/{materialId}/status")
    public ApiResponse<MaterialStatusResponse> findStatus(@AuthMember Long memberId, @PathVariable Long materialId) {
        Material material = materialService.findStatus(memberId, materialId);

        return ApiResponse.success(MaterialStatusResponse.from(material));
    }

}
