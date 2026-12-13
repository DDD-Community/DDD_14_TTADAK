package com.ttadak.material.presentation;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.domain.Material;
import com.ttadak.material.presentation.dto.MaterialRenameRequest;
import com.ttadak.material.presentation.dto.MaterialRenameResponse;
import com.ttadak.material.presentation.dto.MaterialStatusResponse;
import com.ttadak.material.presentation.dto.MaterialUploadRequest;
import com.ttadak.material.presentation.dto.MaterialUploadResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/materials")
@RequiredArgsConstructor
@RestController
class MaterialController extends MaterialControllerDocs {

    private final MaterialService materialService;

    @Override
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<MaterialUploadResponse> upload(
        @Valid @ModelAttribute MaterialUploadRequest request,
        @AuthMember Long memberId
    ) {
        Material material = switch (request.inputType()) {
            case FILE -> materialService.upload(request.toNewMaterial(), memberId);
            case TEXT -> materialService.paste(request.toNewPastedMaterial(), memberId);
        };

        return ApiResponse.success(MaterialUploadResponse.from(material));
    }

    @Override
    @PatchMapping("/{materialId}")
    public ApiResponse<MaterialRenameResponse> rename(
        @AuthMember Long memberId,
        @PathVariable Long materialId,
        @Valid @RequestBody MaterialRenameRequest request
    ) {
        Material material = materialService.rename(memberId, request.toRenameMaterial(materialId));

        return ApiResponse.success(MaterialRenameResponse.from(material));
    }

    @Override
    @GetMapping("/{materialId}/status")
    public ApiResponse<MaterialStatusResponse> findStatus(@AuthMember Long memberId, @PathVariable Long materialId) {
        Material material = materialService.findStatus(memberId, materialId);

        return ApiResponse.success(MaterialStatusResponse.from(material));
    }

    @Override
    @DeleteMapping("/{materialId}")
    public ApiResponse<Void> delete(@AuthMember Long memberId, @PathVariable Long materialId) {
        materialService.delete(memberId, materialId);

        return ApiResponse.success();
    }

}
