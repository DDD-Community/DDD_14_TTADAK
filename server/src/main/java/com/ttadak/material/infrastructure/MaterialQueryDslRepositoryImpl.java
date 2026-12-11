package com.ttadak.material.infrastructure;

import static com.ttadak.material.domain.QMaterial.material;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.shared.entity.EntityStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

@RequiredArgsConstructor
class MaterialQueryDslRepositoryImpl implements MaterialQueryDslRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Slice<Material> findAll(Long memberId, Pageable pageable, OrderSpecifier<?>... orders) {
        List<Material> materials = queryFactory.selectFrom(material)
            .where(
                material.memberId.eq(memberId),
                material.status.eq(EntityStatus.ACTIVE),
                material.processingStatus.in(ProcessingStatus.LISTED)
                    .or(material.failureReason.eq(FailureReason.SPLIT_FAILED))
            )
            .orderBy(orders)
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize() + 1L)
            .fetch();

        boolean hasNext = materials.size() > pageable.getPageSize();
        List<Material> content = hasNext ? materials.subList(0, pageable.getPageSize()) : materials;

        return new SliceImpl<>(content, pageable, hasNext);
    }

}
