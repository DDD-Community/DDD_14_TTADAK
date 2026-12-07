package com.ttadak.material.presentation;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.presentation.dto.MaterialDetailResponse;
import com.ttadak.material.presentation.dto.MaterialUploadRequest;
import com.ttadak.material.presentation.dto.MaterialUploadResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/materials")
@RequiredArgsConstructor
@RestController
class MaterialController extends MaterialControllerDocs {

    private final MaterialService materialService;

    @Override
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<MaterialUploadResponse> upload(
        @Valid @ModelAttribute MaterialUploadRequest request,
        @AuthMember Long memberId
    ) {
        return ApiResponse
            .success(MaterialUploadResponse.from(materialService.upload(request.toNewMaterial(), memberId)));
    }

    @Override
    @GetMapping("/{materialId}")
    public ApiResponse<MaterialDetailResponse> findMaterial(@PathVariable Long materialId, @AuthMember Long memberId) {
        return ApiResponse.success(MaterialDetailResponse.from(materialService.findMaterial(materialId, memberId)));
    }

}
