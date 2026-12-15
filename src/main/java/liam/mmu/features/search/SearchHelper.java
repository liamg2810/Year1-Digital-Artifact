package liam.mmu.features.search;

import liam.mmu.data.DbSet;
import liam.mmu.features.helpers.InputHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Shared filtering and prompt utilities for entity search classes.
 */
final class SearchHelper {

    private SearchHelper() {
    }

    static <T> List<T> filter(DbSet<T, Integer> set, Predicate<T> predicate) {
        List<T> results = new ArrayList<>();
        for (T item : set.getAll()) {
            if (predicate.test(item)) {
                results.add(item);
            }
        }
        return List.copyOf(results);
    }

    static boolean containsIgnoreCase(String value, String query) {
        if (value == null || query == null || query.isBlank()) {
            return false;
        }
        return value.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }

    static <T> List<T> wrapSingle(T item) {
        return item == null ? List.of() : List.of(item);
    }

    static <T> List<T> promptById(DbSet<T, Integer> set) {
        System.out.println("Please enter the ID:");
        return wrapSingle(set.findById(InputHelper.readInt()));
    }
}
