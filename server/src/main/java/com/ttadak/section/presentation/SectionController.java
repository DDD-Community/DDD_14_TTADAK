package com.ttadak.section.presentation;

import com.ttadak.section.application.SectionService;
import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.presentation.dto.DraftResponse;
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
class SectionController extends SectionControllerDocs {

    private final SectionService sectionService;

    @Override
    @GetMapping("/{materialId}/draft")
    public ApiResponse<DraftResponse> findDraft(@AuthMember Long memberId, @PathVariable Long materialId) {
        MaterialDraft materialDraft = sectionService.findDraft(memberId, materialId);

        return ApiResponse.success(DraftResponse.from(materialDraft));
    }

}
