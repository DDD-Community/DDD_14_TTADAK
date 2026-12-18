package com.ttadak.material.implement;

import com.ttadak.material.domain.FailureReason;

/**
 * 파일의 문제로 글을 뽑지 못했다. 다시 시도해도 같아서 다시 시도하지 않고, 자료는 그 파일의 순번과 이 실패 이유로 실패한다. 실패 이유는 정적 팩토리가 정하는
 * 다섯 가지뿐이다 (R-MAT-9).
 */
public class UnextractableFileException extends RuntimeException {

    private final FailureReason reason;

    private UnextractableFileException(FailureReason reason, String detail) {
        super(reason + " - " + detail);
        this.reason = reason;
    }

    private UnextractableFileException(FailureReason reason, String detail, Throwable cause) {
        super(reason + " - " + detail, cause);
        this.reason = reason;
    }

    /** 글 파일이 아니거나 글자 인코딩을 판별하지 못했다. */
    public static UnextractableFileException encodingNotDetected(String detail) {
        return new UnextractableFileException(FailureReason.ENCODING_FAILED, detail);
    }

    /** 그 형식이 아니거나, 손상됐거나, 암호가 걸렸거나(docx), 글자가 깨졌다(PDF). */
    public static UnextractableFileException notReadable(String detail) {
        return new UnextractableFileException(FailureReason.EXTRACTION_FAILED, detail);
    }

    public static UnextractableFileException notReadable(Throwable cause) {
        return new UnextractableFileException(FailureReason.EXTRACTION_FAILED, "파일을 읽지 못함", cause);
    }

    /** 압축을 풀거나 읽는 양이 한도를 넘는다. */
    public static UnextractableFileException contentTooLarge(String detail) {
        return new UnextractableFileException(FailureReason.CONTENT_TOO_LARGE, detail);
    }

    /** 글자가 너무 적어 스캔 PDF로 본다. */
    public static UnextractableFileException scannedPdf(String detail) {
        return new UnextractableFileException(FailureReason.SCANNED_PDF, detail);
    }

    /** PDF를 여는 데 암호가 필요하다. */
    public static UnextractableFileException encryptedPdf(Throwable cause) {
        return new UnextractableFileException(FailureReason.ENCRYPTED_PDF, "암호가 필요함", cause);
    }

    public FailureReason reason() {
        return reason;
    }

}
