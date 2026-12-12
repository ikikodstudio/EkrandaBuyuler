package com.ikikodstudio.ekrandabuyuler.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Lanetler hep en üstte ("+K daha" içinde gizlenmesinler); iki grubun kendi içindeki sıra korunur. */
public final class EnchantmentOrder {
    private EnchantmentOrder() {}

    public static <T> List<T> cursesFirst(List<T> items, Predicate<? super T> isCurse) {
        List<T> result = new ArrayList<>(items.size());
        for (T t : items) if (isCurse.test(t)) result.add(t);
        for (T t : items) if (!isCurse.test(t)) result.add(t);
        return result;
    }
}
