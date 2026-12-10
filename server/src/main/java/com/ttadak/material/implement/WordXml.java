package com.ttadak.material.implement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** docx의 WordprocessingML 요소를 DOM으로 읽는다. {@link DocxExtractor}와 {@link DocxNumbering}이 함께 쓴다. */
final class WordXml {

    static final String W = "http://schemas.openxmlformats.org/wordprocessingml/2006/main";

    private WordXml() {
    }

    static boolean is(Node node, String localName) {
        return W.equals(node.getNamespaceURI()) && localName.equals(node.getLocalName());
    }

    static List<Node> children(Node parent, String localName) {
        List<Node> children = new ArrayList<>();
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (is(child, localName)) {
                children.add(child);
            }
        }
        return children;
    }

    /**
     * 자식 요소를 찾되, 콘텐츠 컨트롤(`w:sdt`의 `w:sdtContent`)과 사용자 XML(`w:customXml`)로 감싼 것은 열고 들어가 찾는다. 예: 표의 행, 행의 칸, 칸의 문단
     */
    static List<Node> contents(Node parent, String localName) {
        List<Node> contents = new ArrayList<>();
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (is(child, localName)) {
                contents.add(child);
            } else if (is(child, "sdt")) {
                children(child, "sdtContent").forEach(content -> contents.addAll(contents(content, localName)));
            } else if (is(child, "customXml")) {
                contents.addAll(contents(child, localName));
            }
        }
        return contents;
    }

    static Optional<Node> child(Node parent, String localName) {
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (is(child, localName)) {
                return Optional.of(child);
            }
        }
        return Optional.empty();
    }

    /** 자식 요소의 `w:val` 값. 예: `<w:numFmt w:val="decimal"/>` */
    static Optional<String> childValue(Node parent, String localName) {
        return child(parent, localName).flatMap(child -> attribute(child, "val"));
    }

    static Optional<String> attribute(Node node, String localName) {
        String value = ((Element) node).getAttributeNS(W, localName);
        return value == null || value.isEmpty() ? Optional.empty() : Optional.of(value);
    }

}
