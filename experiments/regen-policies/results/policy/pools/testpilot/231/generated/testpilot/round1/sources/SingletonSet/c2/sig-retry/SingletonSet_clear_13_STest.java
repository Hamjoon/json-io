package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClearThrowsUnsupportedOperationException() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("element");

        // Verify the set is initially non‑empty and contains the element
        assertFalse("Set should not be empty before clear()", set.isEmpty());
        assertEquals("Set should have size 1 before clear()", 1, set.size());
        assertTrue("Set should contain the element before clear()", set.contains("element"));

        // Attempt to clear and expect an UnsupportedOperationException
        try {
            set.clear();
            fail("Expected UnsupportedOperationException when calling clear() on a SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify the set is unchanged after the failed clear attempt
        assertFalse("Set should still not be empty after failed clear()", set.isEmpty());
        assertEquals("Set size should still be 1 after failed clear()", 1, set.size());
        assertTrue("Set should still contain the element after failed clear()", set.contains("element"));
    }

    @Test
    public void testSecondClearThrowsUnsupportedOperationException() {
        // Create a SingletonSet containing a single element
        SingletonSet<Integer> set = new SingletonSet<>(42);

        // First clear attempt should throw
        try {
            set.clear();
            fail("Expected UnsupportedOperationException on first clear()");
        } catch (UnsupportedOperationException ignored) {
        }

        // Second clear attempt should also throw
        try {
            set.clear();
            fail("Expected UnsupportedOperationException on second clear()");
        } catch (UnsupportedOperationException ignored) {
        }

        // Ensure the set remains unchanged
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
        assertTrue(set.contains(42));
    }
}
