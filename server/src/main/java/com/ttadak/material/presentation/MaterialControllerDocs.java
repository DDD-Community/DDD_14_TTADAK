package com.ttadak.material.presentation;

import com.ttadak.material.presentation.dto.MaterialDetailResponse;
import com.ttadak.material.presentation.dto.MaterialUploadRequest;
import com.ttadak.material.presentation.dto.MaterialUploadResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Material", description = "자료")
public abstract class MaterialControllerDocs {

    @Operation(summary = "자료 올리기", description = """
        txt 파일을 올려 자료를 만든다. 파일에서 글을 뽑는 일은 따로 실행하고, 자료는 처리 상태가 EXTRACTING인 채로 201로 돌아온다. 뽑기가 끝나면 처리 상태가 SPLITTING이나 FAILED가 된다.

        - txt가 아닌 파일이면 MATERIAL_INVALID_FILE_TYPE(400)이다.
        - 파일 하나나 합계가 20MB를 넘으면 MATERIAL_FILE_TOO_LARGE(400)다.
        - 0바이트 파일이면 MATERIAL_EMPTY_FILE(400)이다.
        - 파일이 10개를 넘으면 MATERIAL_TOO_MANY_FILES(400)다.
        - 파일 내용이 txt가 아니면(앞 8KB에 0x00) MATERIAL_INVALID_SIGNATURE(400)다.
        - 자료 이름이 비었거나 30자를 넘거나, 파일이 없거나, 입력 방식이 없거나 FILE이 아니면 DEFAULT_VALIDATION_FAILED(400)다.
        - 액세스 토큰이 없거나 확인되지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 뽑기를 기다리는 자료가 많아 맡기지 못하면 MATERIAL_UPLOAD_BUSY(503)다. 그 자료는 FAILED(EXTRACTION_FAILED)로 남는다.
        """)
    public abstract ApiResponse<MaterialUploadResponse> upload(MaterialUploadRequest request, Long memberId);

    @Operation(summary = "자료 조회", description = """
        자료 하나를 조회한다. 올린 뒤 처리 상태를 확인하는 데 쓴다.

        - 처리 상태가 FAILED이면 실패 사유(failureReason)가 있다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료이면 DEFAULT_NOT_FOUND(404)다.
        - 액세스 토큰이 없거나 확인되지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        """)
    public abstract ApiResponse<MaterialDetailResponse> findMaterial(
        @Parameter(description = "자료 id") Long materialId,
        Long memberId
    );

}
