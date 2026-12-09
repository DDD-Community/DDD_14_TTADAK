package com.ttadak.material.presentation;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.domain.Material;
import com.ttadak.material.presentation.dto.MaterialUploadRequest;
import com.ttadak.material.presentation.dto.MaterialUploadResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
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
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<MaterialUploadResponse> upload(
        @Valid @ModelAttribute MaterialUploadRequest request,
        @AuthMember Long memberId
    ) {
        Material material = materialService.upload(request.toNewMaterial(), memberId);

        return ApiResponse.success(MaterialUploadResponse.from(material));
    }

}
