package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAddThrowsUnsupportedOperationException() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // The SingletonSet implementation does not support adding elements.
        // Verify that calling add throws the expected exception.
        try {
            set.add("first");
            fail("Expected UnsupportedOperationException when adding to SingletonSet");
        } catch (UnsupportedOperationException e) {
            // Expected path – nothing to do.
        }

        // The set should still be empty after the failed add attempt.
        assertEquals("Set should remain empty after failed add", 0, set.size());
        assertFalse("Set should not contain any element", set.contains("first"));
    }
}
