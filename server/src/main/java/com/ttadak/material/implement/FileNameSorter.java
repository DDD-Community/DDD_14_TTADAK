package com.ttadak.material.implement;

import com.ibm.icu.text.Collator;
import com.ibm.icu.text.RuleBasedCollator;
import com.ibm.icu.util.ULocale;
import java.util.Comparator;
import java.util.List;

/**
 * 올린 파일을 화면과 같은 한국어 정렬로 놓는다. 이름의 숫자는 수의 크기로 비교해 `2주차`가 `10주차`보다 앞이다.
 */
public final class FileNameSorter {

    private static final Comparator<Object> KOREAN = koreanCollator();

    private FileNameSorter() {
    }

    public static List<MaterialFile> sort(List<MaterialFile> files) {
        return files.stream()
            .sorted(Comparator.comparing(MaterialFile::fileName, KOREAN))
            .toList();
    }

    private static Comparator<Object> koreanCollator() {
        RuleBasedCollator collator = (RuleBasedCollator) Collator.getInstance(ULocale.KOREAN);
        collator.setStrength(Collator.PRIMARY);
        collator.setNumericCollation(true);

        return collator.freeze();
    }

}
