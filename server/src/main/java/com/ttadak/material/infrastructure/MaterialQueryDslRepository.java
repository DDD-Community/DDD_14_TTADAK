package com.ttadak.material.infrastructure;

import com.querydsl.core.types.OrderSpecifier;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface MaterialQueryDslRepository {

    /**
     * 삭제되지 않은 회원의 자료 중 내 자료 목록에 오는 자료를 orders 순서로 한 페이지 찾는다. 목록에 오는 자료는 처리 상태가 {@link ProcessingStatus#LISTED}이거나 실패
     * 이유가 SPLIT_FAILED다.
     */
    Slice<Material> findAll(Long memberId, Pageable pageable, OrderSpecifier<?>... orders);

}
