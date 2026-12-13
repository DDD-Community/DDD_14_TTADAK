package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.MaterialContent;
import com.ttadak.shared.entity.EntityStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface MaterialContentRepository extends JpaRepository<MaterialContent, Long> {

    Optional<MaterialContent> findByMaterialIdAndStatus(Long materialId, EntityStatus status);

    @Query("""
        SELECT new com.ttadak.material.infrastructure.DraftSectionCount(
            c.materialId,
            cast(function('jsonb_array_length', c.draft) as integer)
        )
        FROM MaterialContent c
        WHERE c.materialId IN :materialIds AND c.status = :status
        """)
    List<DraftSectionCount> findDraftSectionCountsByMaterialIdInAndStatus(
        Collection<Long> materialIds,
        EntityStatus status
    );

    /** 원문과 초안이 커서 엔티티로 읽지 않고 삭제 상태로 바꾼다. */
    @Modifying
    @Query("""
        update MaterialContent mc
        set mc.status = com.ttadak.shared.entity.EntityStatus.DELETED,
            mc.deletedAt = :deletedAt,
            mc.updatedAt = :deletedAt
        where mc.materialId = :materialId
            and mc.status = :status
        """)
    int softDeleteByMaterialIdAndStatus(Long materialId, EntityStatus status, LocalDateTime deletedAt);

    /** 원문과 초안이 커서 엔티티로 읽지 않고 자료 본문의 행을 DB에서 지운다. 삭제 상태인지 보지 않는다. */
    @Modifying
    @Query("delete from MaterialContent mc where mc.materialId in :materialIds")
    int deleteByMaterialIdIn(Collection<Long> materialIds);

}
