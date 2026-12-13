package com.ttadak.material.implement;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Set;
import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

/**
 * 쪽을 읽기 전에 PDF에 실제로 달린 쪽을 세어, 2,000쪽을 넘으면 {@code CONTENT_TOO_LARGE}로 실패한다 (56 AC-20·21). 쪽 트리에 적힌 쪽 수({@code /Count})는
 * 틀린 경우가 있어 쓰지 않는다 (56 AC-22). PDFBox의 쪽 반복자는 만들 때 모든 쪽을 메모리에 모으므로, 쪽 트리의 {@code /Kids}를 직접 따라가며 2,001쪽째에서
 * 멈춘다. 쪽을 가리는 규칙은 PDFBox의 쪽 반복자와 같다. {@code /Kids}가 있거나 종류가 {@code /Pages}면 가지이고, 아니면 종류가 {@code /Page}인 것만 쪽이다.
 */
@Component
class PdfPageCounter {

    // 이보다 많으면 쪽당 평균 50자를 채워도 원문이 100,000자를 넘는다 (56 AC-20)
    private static final int MAX_PAGES = 2_000;

    void validate(PDDocument document) {
        COSDictionary root = document.getPages().getCOSObject();
        if (!isBranch(root)) {
            return;
        }
        // 같은 가지를 두 번 따라가지 않는다. 손상된 PDF는 가지가 돌아서 자기를 가리키기도 한다
        Set<COSDictionary> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        // 쪽 트리는 아주 깊을 수 있어, 재귀하지 않고 따라가는 중인 가지를 쌓는다
        Deque<Branch> path = new ArrayDeque<>();
        path.push(new Branch(root));
        int pageCount = 0;
        while (!path.isEmpty()) {
            Branch branch = path.peek();
            if (!branch.hasNext()) {
                path.pop();
                continue;
            }
            if (!(branch.next() instanceof COSDictionary node) || visited.contains(node)) {
                continue;
            }
            if (isBranch(node)) {
                if (node.containsKey(COSName.KIDS)) {
                    visited.add(node);
                }
                path.push(new Branch(node));
            } else if (COSName.PAGE.equals(node.getCOSName(COSName.TYPE)) && ++pageCount > MAX_PAGES) {
                throw UnextractableFileException.contentTooLarge("PDF 쪽 수 초과 - limit=" + MAX_PAGES);
            }
        }
    }

    private static boolean isBranch(COSDictionary node) {
        return COSName.PAGES.equals(node.getCOSName(COSName.TYPE)) || node.containsKey(COSName.KIDS);
    }

    /** 쪽 트리의 가지 하나와, 그 가지의 {@code /Kids}에서 다음에 볼 자리. {@code /Kids}의 항목은 볼 때 하나씩 읽는다. */
    private static final class Branch {

        private final COSArray kids;
        private int next;

        private Branch(COSDictionary node) {
            COSArray array = node.getCOSArray(COSName.KIDS);
            this.kids = array == null ? new COSArray() : array;
        }

        private boolean hasNext() {
            return next < kids.size();
        }

        private Object next() {
            return kids.getObject(next++);
        }

    }

}
