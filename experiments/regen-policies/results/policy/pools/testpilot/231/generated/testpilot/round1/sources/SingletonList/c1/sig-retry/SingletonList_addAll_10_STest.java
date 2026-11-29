package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 * <p>
 * {@code SingletonList} is immutable – any attempt to add elements should
 * result in an {@link UnsupportedOperationException}. The original test
 * incorrectly expected the list to grow. This version verifies that the
 * proper exception is thrown for both non‑empty and empty collections.
 * </p>
 */
public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAllWithNonEmptyCollectionThrows() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("first");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());
        assertEquals("Initial element should be 'first'", "first", list.get(0));

        // Adding any collection (non‑empty) must throw UnsupportedOperationException
        List<String> toAdd = Arrays.asList("second", "third");
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> list.addAll(toAdd));

        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    public void testAddAllWithEmptyCollectionThrows() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("first");

        // Adding an empty collection must also throw UnsupportedOperationException
        List<String> empty = Collections.emptyList();
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> list.addAll(empty));

        assertEquals("Cannot add items to SingletonList", ex.getMessage());

        // Ensure the list remains unchanged
        assertEquals("Size should remain 1 after failed addAll", 1, list.size());
        assertThat(list, Matchers.contains("first"));
    }
}
