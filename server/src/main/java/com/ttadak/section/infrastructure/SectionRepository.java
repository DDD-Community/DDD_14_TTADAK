package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.shared.entity.EntityStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SectionRepository extends JpaRepository<Section, Long> {

    Optional<Section> findByIdAndStatus(Long id, EntityStatus status);

    List<Section> findAllByMaterialIdAndStatus(Long materialId, EntityStatus status);

    @Query("select s.id from Section s where s.materialId = :materialId and s.status = :status")
    List<Long> findIdsByMaterialIdAndStatus(Long materialId, EntityStatus status);

    /** 삭제 상태인지 보지 않고 자료들의 회차 id를 읽는다. */
    @Query("select s.id from Section s where s.materialId in :materialIds")
    List<Long> findIdsByMaterialIdIn(Collection<Long> materialIds);

    /** 회차의 행을 DB에서 지운다. 삭제 상태인지 보지 않는다. */
    @Modifying
    @Query("delete from Section s where s.id in :ids")
    int deleteByIdIn(Collection<Long> ids);

    /** 회차의 글이 커서 엔티티로 읽지 않고 삭제 상태로 바꾼다. */
    @Modifying
    @Query("""
        update Section s
        set s.status = com.ttadak.shared.entity.EntityStatus.DELETED,
            s.deletedAt = :deletedAt,
            s.updatedAt = :deletedAt
        where s.id in :ids
            and s.status = :status
        """)
    int softDeleteByIdInAndStatus(Collection<Long> ids, EntityStatus status, LocalDateTime deletedAt);

    List<SectionSummary> findAllByMaterialIdAndStatusOrderBySectionOrder(Long materialId, EntityStatus status);

    @Query("""
        SELECT new com.ttadak.section.infrastructure.MaterialSectionTotal(s.materialId, COUNT(s), SUM(s.characterCount))
        FROM Section s
        WHERE s.materialId IN :materialIds AND s.status = :status
        GROUP BY s.materialId
        """)
    List<MaterialSectionTotal> findTotalsByMaterialIdInAndStatus(Collection<Long> materialIds, EntityStatus status);

}
