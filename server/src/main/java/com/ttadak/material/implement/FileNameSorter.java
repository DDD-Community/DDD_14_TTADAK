package com.ttadak.material.implement;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 올린 파일을 파일 이름의 자연 정렬 순서로 놓는다. 이름의 숫자는 수의 크기로 비교해 `2주차`가 `10주차`보다 앞이다 (LOG-104 파일 순서).
 */
public final class FileNameSorter {

    private static final Pattern CHUNK = Pattern.compile("\\d+|\\D+");
    private static final Comparator<String> NATURAL = FileNameSorter::compareNatural;

    private FileNameSorter() {
    }

    public static List<MaterialFile> sort(List<MaterialFile> files) {
        return files.stream()
            .sorted(Comparator.comparing(MaterialFile::fileName, NATURAL))
            .toList();
    }

    private static int compareNatural(String left, String right) {
        Matcher leftChunks = CHUNK.matcher(left);
        Matcher rightChunks = CHUNK.matcher(right);
        while (leftChunks.find() && rightChunks.find()) {
            int result = compareChunk(leftChunks.group(), rightChunks.group());
            if (result != 0) {
                return result;
            }
        }
        return Integer.compare(left.length(), right.length());
    }

    private static int compareChunk(String left, String right) {
        if (isNumber(left) && isNumber(right)) {
            return new BigInteger(left).compareTo(new BigInteger(right));
        }
        return left.compareTo(right);
    }

    private static boolean isNumber(String chunk) {
        return Character.isDigit(chunk.charAt(0));
    }

}
