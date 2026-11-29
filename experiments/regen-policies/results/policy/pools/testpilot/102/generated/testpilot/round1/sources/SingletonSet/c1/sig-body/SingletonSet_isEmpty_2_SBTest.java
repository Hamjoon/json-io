package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // The set should be empty initially
        assertTrue("Newly created SingletonSet must be empty", set.isEmpty());

        // Add an element
        boolean added = set.add("element");
        assertTrue("Adding a new element should return true", added);

        // After adding, the set must no longer be empty
        assertFalse("SingletonSet should not be empty after adding an element", set.isEmpty());

        // Remove the element (if supported) and verify emptiness again
        // Some implementations may not support remove; guard with try/catch
        try {
            boolean removed = set.remove("element");
            assertTrue("Removing the element should return true", removed);
            assertTrue("SingletonSet should be empty after removing the element", set.isEmpty());
        } catch (UnsupportedOperationException ignored) {
            // If remove is not supported, the test ends here; the earlier assertions already verify isEmpty()
        }
    }
}
