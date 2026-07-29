package com.health.app.util;

import com.health.app.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchUtilTest {

    @Test
    void search_withSinglePredicate() {
        List<String> items = List.of("apple", "banana", "cherry", "apricot");
        List<String> result = SearchUtil.search(items, s -> s.startsWith("a"));
        assertEquals(2, result.size());
        assertTrue(result.contains("apple"));
        assertTrue(result.contains("apricot"));
    }

    @Test
    void search_withMultiplePredicates() {
        List<Integer> items = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> result = SearchUtil.search(items,
                n -> n > 3,
                n -> n < 8);
        assertEquals(3, result.size());
        assertTrue(result.contains(4));
        assertTrue(result.contains(5));
        assertTrue(result.contains(6));
    }

    @Test
    void search_noMatch_returnsEmpty() {
        List<String> items = List.of("a", "b", "c");
        List<String> result = SearchUtil.search(items, s -> s.equals("z"));
        assertTrue(result.isEmpty());
    }

    @Test
    void sort_ascending() {
        List<Integer> items = List.of(5, 2, 8, 1, 9);
        List<Integer> result = SearchUtil.sort(items, Integer::compareTo);
        assertEquals(List.of(1, 2, 5, 8, 9), result);
    }

    @Test
    void sort_descending() {
        List<Integer> items = List.of(5, 2, 8, 1, 9);
        List<Integer> result = SearchUtil.sort(items, (a, b) -> b - a);
        assertEquals(List.of(9, 8, 5, 2, 1), result);
    }

    @Test
    void paginate_firstPage() {
        List<Integer> items = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> result = SearchUtil.paginate(items, 1, 3);
        assertEquals(List.of(1, 2, 3), result);
    }

    @Test
    void paginate_secondPage() {
        List<Integer> items = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> result = SearchUtil.paginate(items, 2, 3);
        assertEquals(List.of(4, 5, 6), result);
    }

    @Test
    void paginate_lastPagePartial() {
        List<Integer> items = List.of(1, 2, 3, 4, 5);
        List<Integer> result = SearchUtil.paginate(items, 2, 3);
        assertEquals(List.of(4, 5), result);
    }

    @Test
    void paginate_pageBeyondRange_returnsEmpty() {
        List<Integer> items = List.of(1, 2, 3);
        List<Integer> result = SearchUtil.paginate(items, 5, 2);
        assertTrue(result.isEmpty());
    }

    @Test
    void paginate_invalidPage_throws() {
        List<Integer> items = List.of(1, 2, 3);
        assertThrows(ValidationException.class, () -> SearchUtil.paginate(items, 0, 2));
    }

    @Test
    void paginate_invalidPageSize_throws() {
        List<Integer> items = List.of(1, 2, 3);
        assertThrows(ValidationException.class, () -> SearchUtil.paginate(items, 1, 0));
    }

    @Test
    void printPageInfo_doesNotThrow() {
        List<Integer> items = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        assertDoesNotThrow(() -> SearchUtil.printPageInfo(items, 1, 3));
    }
}
