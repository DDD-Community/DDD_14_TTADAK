package com.ttadak.study.presentation;

import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import com.ttadak.study.application.StudyService;
import com.ttadak.study.application.dto.OpenedStudy;
import com.ttadak.study.application.dto.StudyResult;
import com.ttadak.study.presentation.dto.StudyCellCountsRecordRequest;
import com.ttadak.study.presentation.dto.StudyOpenRequest;
import com.ttadak.study.presentation.dto.StudyOpenResponse;
import com.ttadak.study.presentation.dto.StudyResultResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
class StudyController extends StudyControllerDocs {

    private final StudyService studyService;

    @Override
    @PostMapping("/sections/{sectionId}/study-records")
    public ApiResponse<StudyOpenResponse> open(
        @AuthMember Long memberId,
        @PathVariable Long sectionId,
        @Valid @RequestBody StudyOpenRequest request
    ) {
        OpenedStudy openedStudy = studyService.open(memberId, request.toOpenStudy(sectionId));

        return ApiResponse.success(StudyOpenResponse.from(openedStudy));
    }

    @Override
    @PutMapping("/study-records/{studyRecordId}/cell-counts")
    public ApiResponse<StudyResultResponse> recordCellCounts(
        @AuthMember Long memberId,
        @PathVariable Long studyRecordId,
        @Valid @RequestBody StudyCellCountsRecordRequest request
    ) {
        StudyResult studyResult = studyService.recordCellCounts(
            memberId,
            request.toRecordCellCounts(studyRecordId)
        );

        return ApiResponse.success(StudyResultResponse.from(studyResult));
    }

}
