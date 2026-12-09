package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.Material;
import com.ttadak.shared.entity.EntityStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

}
