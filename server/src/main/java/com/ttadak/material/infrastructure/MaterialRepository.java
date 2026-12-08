package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findAllByProcessingStatusAndCreatedAtBefore(
        ProcessingStatus processingStatus,
        LocalDateTime createdAt
    );

}
