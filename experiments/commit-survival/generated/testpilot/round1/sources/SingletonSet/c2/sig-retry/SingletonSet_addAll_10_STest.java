package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    /**
     * The {@code SingletonSet} does not support bulk addition via {@code addAll}.
     * It should throw {@link UnsupportedOperationException} for any collection,
     * regardless of its size.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWithMultipleElements() {
        SingletonSet<String> set = new SingletonSet<>();
        List<String> elements = Arrays.asList("first", "second", "third");
        set.addAll(elements); // should throw
    }

    /**
     * Adding an empty collection should also result in an
     * {@link UnsupportedOperationException} because the operation itself is not
     * supported, not because the collection is empty.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWithEmptyCollection() {
        SingletonSet<String> set = new SingletonSet<>();
        set.addAll(Collections.emptyList()); // should throw
    }

    /**
     * When the set already contains an element, calling {@code addAll} must still
     * throw {@link UnsupportedOperationException}. The existing element must
     * remain unchanged.
     */
    @Test
    public void testAddAllWhenElementAlreadyPresent() {
        SingletonSet<String> set = new SingletonSet<>();
        // First, add a single element using the supported {@code add} method.
        assertTrue(set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));

        // Now verify that {@code addAll} is unsupported even though the set is
        // non‑empty.
        try {
            set.addAll(Collections.singletonList("newElement"));
            fail("Expected UnsupportedOperationException when calling addAll on a non‑empty SingletonSet");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Ensure the original element is still present and unchanged.
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
        assertFalse(set.contains("newElement"));
    }
}
