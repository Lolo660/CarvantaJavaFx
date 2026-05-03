package org.example.carvanta.model.generic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class CollectionOps {

    private CollectionOps() {}

    public static <T> List<T> filter(Collection<T> source, Predicate<? super T> predicate) {
        List<T> out = new ArrayList<>();
        for (T item : source) {
            if (predicate.test(item)) {
                out.add(item);
            }
        }
        return out;
    }

    public static <T> List<T> sortedCopy(Collection<T> source, Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>(source);
        Collections.sort(copy, comparator);
        return copy;
    }
}
