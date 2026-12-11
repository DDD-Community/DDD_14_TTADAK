package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.MaterialContent;
import com.ttadak.shared.entity.EntityStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialContentRepository extends JpaRepository<MaterialContent, Long> {

    Optional<MaterialContent> findByMaterialIdAndStatus(Long materialId, EntityStatus status);

    List<ContentDraft> findAllByMaterialIdInAndStatus(Collection<Long> materialIds, EntityStatus status);

}
