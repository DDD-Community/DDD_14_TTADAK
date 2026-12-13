package com.ttadak.material.implement;

import com.ttadak.material.domain.Material;
import java.util.List;

/** 자료 한 페이지와 다음 페이지가 있는지. */
public record MaterialSlice(
    List<Material> materials,
    boolean hasNext
) {

    public boolean isEmpty() {
        return materials.isEmpty();
    }

    public List<Long> materialIds() {
        return materials.stream()
            .map(Material::getId)
            .toList();
    }

}
