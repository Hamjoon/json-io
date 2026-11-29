package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClear() {
        // ----- Scenario 1: clear a non‑empty SingletonSet -----
        // Create a set that already contains a single element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // Verify the set is populated before clear().
        assertEquals("Set should contain one element before clear()", 1, set.size());
        assertTrue("Set should report it contains the element before clear()", set.contains("hello"));
        assertFalse("Iterator should have a next element before clear()", !set.iterator().hasNext());

        // Perform the clear operation.
        set.clear();

        // Verify the set is now empty.
        assertEquals("Set should be empty after clear()", 0, set.size());
        assertTrue("Set should report empty after clear()", set.isEmpty());
        assertFalse("Set should not contain the previous element after clear()", set.contains("hello"));
        assertFalse("Iterator should have no elements after clear()", set.iterator().hasNext());

        // ----- Scenario 2: clear an already empty SingletonSet -----
        // Create an empty set (using the no‑arg constructor).
        SingletonSet<Integer> emptySet = new SingletonSet<>();

        // Verify it starts empty.
        assertEquals("Empty set should have size 0 before clear()", 0, emptySet.size());
        assertTrue("Empty set should report empty before clear()", emptySet.isEmpty());

        // Clear the already empty set – should be a no‑op and not throw.
        emptySet.clear();

        // Verify it remains empty.
        assertEquals("Empty set should still have size 0 after clear()", 0, emptySet.size());
        assertTrue("Empty set should still report empty after clear()", emptySet.isEmpty());
    }
}
