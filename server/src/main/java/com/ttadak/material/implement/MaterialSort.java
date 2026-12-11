package com.ttadak.material.implement;

import static com.ttadak.material.domain.QMaterial.material;

import com.querydsl.core.types.OrderSpecifier;

public enum MaterialSort {

    RECENTLY_STUDIED {

        @Override
        OrderSpecifier<?>[] orders() {
            return new OrderSpecifier<?>[]{material.lastStudiedAt.coalesce(material.createdAt).desc(),
                material.id.desc()};
        }

    },
    RECENTLY_ADDED {

        @Override
        OrderSpecifier<?>[] orders() {
            return new OrderSpecifier<?>[]{material.id.desc()};
        }

    },
    TITLE {

        @Override
        OrderSpecifier<?>[] orders() {
            return new OrderSpecifier<?>[]{material.title.asc(), material.id.desc()};
        }

    };

    abstract OrderSpecifier<?>[] orders();

}
