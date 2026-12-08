package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.Material;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {

}
