package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmptyAndAdd() {
        // Create a new, empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Verify that a freshly created set reports as empty
        assertTrue("New SingletonSet should be empty", set.isEmpty());

        // Add a single element and verify that the set is no longer empty
        set.add("testElement");
        assertFalse("SingletonSet with an element should not be empty", set.isEmpty());
    }

    @Test
    public void testRemoveUnsupported() {
        // Create a set and add an element
        SingletonSet<String> set = new SingletonSet<>();
        set.add("testElement");

        // Verify that remove is not supported and throws the expected exception
        try {
            set.remove("testElement");
            fail("Expected UnsupportedOperationException when calling remove on SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected path – do nothing
        }

        // The set should still contain the element after the failed removal attempt
        assertFalse("SingletonSet should still contain the element after failed removal", set.isEmpty());
    }
}
