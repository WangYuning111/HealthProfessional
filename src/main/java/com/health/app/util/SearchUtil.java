package com.health.app.util;

import com.health.app.exception.ValidationException;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public class SearchUtil {

    private SearchUtil() {}

    @SafeVarargs
    public static <T> List<T> search(List<T> items, Predicate<T>... predicates) {
        return items.stream()
                .filter(item -> {
                    for (Predicate<T> predicate : predicates) {
                        if (!predicate.test(item)) return false;
                    }
                    return true;
                })
                .toList();
    }

    public static <T> List<T> sort(List<T> items, Comparator<T> comparator) {
        return items.stream()
                .sorted(comparator)
                .toList();
    }

    public static <T> List<T> paginate(List<T> items, int page, int pageSize) {
        if (page < 1) throw new ValidationException("Page number must be >= 1");
        if (pageSize < 1) throw new ValidationException("Page size must be >= 1");

        int fromIndex = (page - 1) * pageSize;
        if (fromIndex >= items.size()) {
            return List.of();
        }
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        return items.subList(fromIndex, toIndex);
    }

    public static <T> void printPageInfo(List<T> allItems, int page, int pageSize) {
        int totalPages = (int) Math.ceil((double) allItems.size() / pageSize);
        System.out.println("Page " + page + " of " + totalPages + " (Total: " + allItems.size() + " items)");
    }
}
