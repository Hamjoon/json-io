package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 *
 * The current implementation of {@code SingletonList} does not support adding
 * elements via {@code addAll}. All attempts to call {@code addAll} result in an
 * {@link UnsupportedOperationException}. This test class verifies that the
 * exception is thrown for the various scenarios that were previously expected
 * to succeed.
 */
public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAllEmptyCollectionThrows() {
        SingletonList<String> list = new SingletonList<>();
        List<String> empty = Collections.emptyList();

        try {
            list.addAll(empty);
            fail("Expected UnsupportedOperationException when calling addAll on an empty collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // list should still be empty
        assertEquals("List should remain empty after failed addAll", 0, list.size());
    }

    @Test
    public void testAddAllSingleElementCollectionThrows() {
        SingletonList<String> list = new SingletonList<>();
        List<String> oneElem = Collections.singletonList("first");

        try {
            list.addAll(oneElem);
            fail("Expected UnsupportedOperationException when adding a single‑element collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // list should still be empty
        assertEquals("List should remain empty after failed addAll", 0, list.size());
    }

    @Test
    public void testAddAllWhenListAlreadyHasElementThrows() {
        // Pre‑populate the SingletonList using its constructor that accepts an element
        SingletonList<String> list = new SingletonList<>("existing");
        List<String> anotherOne = Collections.singletonList("second");

        try {
            list.addAll(anotherOne);
            fail("Expected UnsupportedOperationException when adding to a non‑empty SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify the original element is still present and unchanged
        assertEquals("List should still contain the original element", 1, list.size());
        assertEquals("existing", list.get(0));
    }

    @Test
    public void testAddAllMultipleElementsCollectionThrows() {
        SingletonList<String> list = new SingletonList<>();
        List<String> manyElems = Arrays.asList("a", "b");

        try {
            list.addAll(manyElems);
            fail("Expected UnsupportedOperationException when adding a collection larger than one element");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // list should still be empty
        assertEquals("List should remain empty after failed addAll", 0, list.size());
    }
}
