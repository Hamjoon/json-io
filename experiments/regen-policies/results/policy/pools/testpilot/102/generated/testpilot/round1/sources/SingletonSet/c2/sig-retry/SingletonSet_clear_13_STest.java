package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClearNonEmptyThrows() {
        // Create a set that already contains a single element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // Verify the set is populated before clear().
        assertEquals("Set should contain one element before clear()", 1, set.size());
        assertTrue("Set should report it contains the element before clear()", set.contains("hello"));
        assertTrue("Iterator should have a next element before clear()", set.iterator().hasNext());

        // Attempt to clear – the implementation does not support clear and should throw.
        try {
            set.clear();
            fail("Expected UnsupportedOperationException when clearing a non‑empty SingletonSet");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }

        // Verify the set is unchanged after the failed clear attempt.
        assertEquals("Set should still contain one element after failed clear()", 1, set.size());
        assertTrue("Set should still contain the element after failed clear()", set.contains("hello"));
        assertTrue("Iterator should still have a next element after failed clear()", set.iterator().hasNext());
    }

    @Test
    public void testClearEmptyThrows() {
        // Create an empty set (using the no‑arg constructor).
        SingletonSet<Integer> emptySet = new SingletonSet<>();

        // Verify it starts empty.
        assertEquals("Empty set should have size 0 before clear()", 0, emptySet.size());
        assertTrue("Empty set should report empty before clear()", emptySet.isEmpty());

        // Attempt to clear – the implementation does not support clear and should throw.
        try {
            emptySet.clear();
            fail("Expected UnsupportedOperationException when clearing an empty SingletonSet");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }

        // Verify it remains empty after the failed clear attempt.
        assertEquals("Empty set should still have size 0 after failed clear()", 0, emptySet.size());
        assertTrue("Empty set should still report empty after failed clear()", emptySet.isEmpty());
    }
}
