package com.edusphere.repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Проекция для запросов вида «id → количество» (один запрос вместо N+1). */
public interface IdCount {
    Long getId();
    Long getTotal();

    static Map<Long, Long> toMap(Collection<? extends IdCount> rows) {
        Map<Long, Long> map = new HashMap<>();
        for (IdCount row : rows) {
            map.put(row.getId(), row.getTotal());
        }
        return map;
    }
}
