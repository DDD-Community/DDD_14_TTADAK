package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class SplitSourceReaderTest {

    private static final long MEMBER_ID = 1L;

    private final SplitSourceReader splitSourceReader;
    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;

    @Covers("174:AC-4")
    @Test
    void 지운_자료의_원문을_찾으면_빈_값을_돌려준다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.SPLITTING)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );
        materialManager.delete(MEMBER_ID, material.getId(), LocalDateTime.of(2026, 12, 11, 10, 0));

        Optional<SplitSource> splitSource = splitSourceReader.find(material.getId());

        assertThat(splitSource).isEmpty();
    }

    @Covers({"174:AC-4", "174:AC-9"})
    @Test
    void 원문을_찾는_두_조회_사이에_자료를_지우면_오류_없이_빈_값을_돌려준다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.SPLITTING)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );
        var deleted = new AtomicBoolean(false);
        Runnable deleteOnce = () -> {
            if (deleted.compareAndSet(false, true)) {
                materialManager.delete(MEMBER_ID, material.getId(), LocalDateTime.of(2026, 12, 11, 10, 0));
            }
        };
        // 두 저장소 가운데 먼저 불린 조회가 끝난 직후에 삭제를 커밋해, 조회 사이에 삭제가 끼는 순서를 만든다.
        var interleavedReader = new SplitSourceReader(
            runningAfterRead(MaterialRepository.class, materialRepository, deleteOnce),
            runningAfterRead(MaterialContentRepository.class, materialContentRepository, deleteOnce)
        );

        Optional<SplitSource> splitSource = interleavedReader.find(material.getId());

        assertThat(splitSource).isEmpty();
    }

    private static <T> T runningAfterRead(Class<T> type, T repository, Runnable afterRead) {
        return mock(type, invocation -> {
            Object found = invocation.getMethod().invoke(repository, invocation.getArguments());
            afterRead.run();

            return found;
        });
    }

}
