package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemoveThrowsUnsupportedOperationException() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify initial state
        assertEquals("List should contain one element initially", 1, list.size());
        assertEquals("First element should be the one we added", "element", list.get(0));

        // Attempting to remove any element must throw UnsupportedOperationException
        try {
            list.remove("element");
            fail("Expected UnsupportedOperationException when removing the present element");
        } catch (UnsupportedOperationException ignored) {
            // Expected exception
        }

        try {
            list.remove("nonexistent");
            fail("Expected UnsupportedOperationException when removing a non‑present element");
        } catch (UnsupportedOperationException ignored) {
            // Expected exception
        }

        // The list must remain unchanged after the failed removal attempts
        assertEquals("List should still contain one element after failed removals", 1, list.size());
        assertEquals("Original element should remain unchanged", "element", list.get(0));
    }

    @Test
    public void testRemoveOnAnotherSingletonListThrowsException() {
        // Verify that removal on a different SingletonList also throws the same exception
        SingletonList<String> another = new SingletonList<>("another");

        try {
            another.remove("different");
            fail("Expected UnsupportedOperationException when removing a different object");
        } catch (UnsupportedOperationException ignored) {
            // Expected exception
        }

        // Ensure the list is still intact
        assertEquals("List should still contain its original element", 1, another.size());
        assertEquals("Original element should remain unchanged", "another", another.get(0));
    }
}
