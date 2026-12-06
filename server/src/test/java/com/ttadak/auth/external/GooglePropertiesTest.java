package com.ttadak.auth.external;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class GooglePropertiesTest {

    @Test
    void Google_클라이언트_ID가_비어_있으면_설정_값을_만들_수_없다() {
        assertThatThrownBy(
            () -> new GoogleProperties("", List.of("https://accounts.google.com"), "https://example.com/certs")
        ).isInstanceOf(IllegalStateException.class);
    }

}
