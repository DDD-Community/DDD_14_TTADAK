package com.ttadak.material.fixture;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

/**
 * PDF의 바이트를 직접 써서 만든다. PDFBox로 저장하면 객체 스트림과 xref 스트림의 사전을 마음대로 쓸 수 없어서다. 객체의 세대는 모두 0이고, 객체는 쓴
 * 순서대로 놓인다.
 */
public final class PdfBytesFixture {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final Map<Integer, Integer> offsets = new HashMap<>();

    private PdfBytesFixture() {
        text("%PDF-1.7\n");
    }

    public static PdfBytesFixture pdf() {
        return new PdfBytesFixture();
    }

    /** 스트림이 아닌 객체 {@code number}를 쓴다. {@code body}는 객체의 값이다. */
    public PdfBytesFixture object(int number, String body) {
        offsets.put(number, out.size());
        return text(number + " 0 obj\n" + body + "\nendobj\n");
    }

    /** 스트림 객체 {@code number}를 쓴다. 사전에는 {@code dictionary}의 키 뒤에 데이터의 실제 길이를 {@code /Length}로 붙인다. */
    public PdfBytesFixture stream(int number, String dictionary, byte[] data) {
        return streamWithLength(number, dictionary, String.valueOf(data.length), data);
    }

    /** {@link #stream}과 같으나, {@code /Length}의 값을 {@code length} 그대로 쓴다. 간접 참조나 틀린 길이를 쓸 때 쓴다. */
    public PdfBytesFixture streamWithLength(int number, String dictionary, String length, byte[] data) {
        offsets.put(number, out.size());
        text(number + " 0 obj\n<< " + dictionary + " /Length " + length + " >>\nstream\n");
        out.writeBytes(data);
        return text("\nendstream\nendobj\n");
    }

    public PdfBytesFixture text(String text) {
        out.writeBytes(text.getBytes(StandardCharsets.US_ASCII));
        return this;
    }

    /** 파일 끝에 객체 {@code number}의 위치를 가리키는 {@code startxref}를 쓴다. */
    public PdfBytesFixture startxref(int number) {
        return text("startxref\n" + offsetOf(number) + "\n%%EOF\n");
    }

    /** 객체 {@code number}가 시작하는 위치(바이트)다. */
    public int offsetOf(int number) {
        return offsets.get(number);
    }

    public byte[] create() {
        return out.toByteArray();
    }

    /** 풀면 0이 {@code size}바이트인 Flate 데이터다. 아주 큰 크기도 메모리에 모으지 않고 조금씩 압축한다. */
    public static byte[] deflated(long size) {
        ByteArrayOutputStream deflated = new ByteArrayOutputStream();
        byte[] chunk = new byte[1024 * 1024];
        try (OutputStream deflater = new DeflaterOutputStream(deflated, new Deflater(Deflater.BEST_COMPRESSION))) {
            for (long written = 0; written < size; written += chunk.length) {
                deflater.write(chunk, 0, (int) Math.min(chunk.length, size - written));
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return deflated.toByteArray();
    }

    /** 풀면 {@code data}인 Flate 데이터다. */
    public static byte[] deflated(byte[] data) {
        ByteArrayOutputStream deflated = new ByteArrayOutputStream();
        try (OutputStream deflater = new DeflaterOutputStream(deflated)) {
            deflater.write(data);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return deflated.toByteArray();
    }

    /** 풀면 {@code text} 뒤에 0이 {@code size}바이트인 Flate 데이터다. {@code text}는 압축하지 않아 데이터에 글자 그대로 남는다. */
    public static byte[] deflatedAfterText(String text, long size) {
        ByteArrayOutputStream deflated = new ByteArrayOutputStream();
        Deflater deflater = new Deflater(Deflater.NO_COMPRESSION);
        byte[] buffer = new byte[64 * 1024];
        deflater.setInput(text.getBytes(StandardCharsets.US_ASCII));
        while (!deflater.needsInput()) {
            deflated.write(buffer, 0, deflater.deflate(buffer, 0, buffer.length, Deflater.SYNC_FLUSH));
        }
        deflated.write(buffer, 0, deflater.deflate(buffer, 0, buffer.length, Deflater.SYNC_FLUSH));
        deflater.setLevel(Deflater.BEST_COMPRESSION);
        byte[] chunk = new byte[1024 * 1024];
        for (long written = 0; written < size; written += chunk.length) {
            deflater.setInput(chunk, 0, (int) Math.min(chunk.length, size - written));
            while (!deflater.needsInput()) {
                deflated.write(buffer, 0, deflater.deflate(buffer));
            }
        }
        deflater.finish();
        while (!deflater.finished()) {
            deflated.write(buffer, 0, deflater.deflate(buffer));
        }
        deflater.end();
        return deflated.toByteArray();
    }

}
