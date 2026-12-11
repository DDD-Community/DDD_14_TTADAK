package com.ttadak.section.presentation;

import com.ttadak.material.domain.Material;
import com.ttadak.section.application.SectionService;
import com.ttadak.section.application.dto.ConfirmedMaterial;
import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.application.dto.MaterialSections;
import com.ttadak.section.presentation.dto.DraftResponse;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionConfirmResponse;
import com.ttadak.section.presentation.dto.SectionListResponse;
import com.ttadak.section.presentation.dto.SectionResplitRequest;
import com.ttadak.section.presentation.dto.SectionResplitResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/materials")
@RequiredArgsConstructor
@RestController
class SectionController extends SectionControllerDocs {

    private final SectionService sectionService;

    @Override
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PostMapping("/{materialId}/splits")
    public ApiResponse<SectionResplitResponse> resplit(
        @AuthMember Long memberId,
        @PathVariable Long materialId,
        @Valid @RequestBody SectionResplitRequest request
    ) {
        Material material = sectionService.resplit(memberId, request.toResplitDraft(materialId));

        return ApiResponse.success(SectionResplitResponse.from(material));
    }

    @Override
    @PostMapping("/{materialId}/confirmation")
    public ApiResponse<SectionConfirmResponse> confirm(
        @AuthMember Long memberId,
        @PathVariable Long materialId,
        @Valid @RequestBody SectionConfirmRequest request
    ) {
        ConfirmedMaterial confirmedMaterial = sectionService.confirm(memberId, request.toConfirmDraft(materialId));

        return ApiResponse.success(SectionConfirmResponse.from(confirmedMaterial));
    }

    @Override
    @GetMapping("/{materialId}/draft")
    public ApiResponse<DraftResponse> findDraft(@AuthMember Long memberId, @PathVariable Long materialId) {
        MaterialDraft materialDraft = sectionService.findDraft(memberId, materialId);

        return ApiResponse.success(DraftResponse.from(materialDraft));
    }

    @Override
    @GetMapping("/{materialId}/sections")
    public ApiResponse<SectionListResponse> findSections(@AuthMember Long memberId, @PathVariable Long materialId) {
        MaterialSections materialSections = sectionService.findSections(memberId, materialId);

        return ApiResponse.success(SectionListResponse.from(materialSections));
    }

}
