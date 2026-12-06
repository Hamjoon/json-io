package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClearUnsupported() {
        // Create a SingletonSet, add an element and verify its state
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        boolean added = set.add("element");
        assertTrue("add() should return true for a new element", added);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());
        assertEquals("Size should be 1 after adding an element", 1, set.size());
        assertTrue("Set should contain the added element", set.contains("element"));
        assertTrue("Iterator should have a next element", set.iterator().hasNext());

        // clear() is not supported – verify that it throws the expected exception
        try {
            set.clear();
            fail("Expected UnsupportedOperationException when calling clear() on a non‑empty SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the set is unchanged after the failed clear()
        assertFalse("Set should still not be empty after failed clear()", set.isEmpty());
        assertEquals("Size should still be 1 after failed clear()", 1, set.size());
        assertTrue("Set should still contain the element after failed clear()", set.contains("element"));

        // Also verify that clear() on an already empty SingletonSet throws the same exception
        SingletonSet<String> emptySet = new SingletonSet<>();
        try {
            emptySet.clear();
            fail("Expected UnsupportedOperationException when calling clear() on an empty SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Ensure the empty set remains empty
        assertTrue("Empty set should remain empty after failed clear()", emptySet.isEmpty());
        assertEquals("Empty set size should remain 0 after failed clear()", 0, emptySet.size());
    }
}
