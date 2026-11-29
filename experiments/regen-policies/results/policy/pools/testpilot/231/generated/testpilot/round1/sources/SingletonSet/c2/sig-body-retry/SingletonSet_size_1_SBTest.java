package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testEmptySet() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Verify that size is 0 for an uninitialized SingletonSet
        assertEquals("Size should be 0 for an empty SingletonSet", 0, set.size());

        // Adding to a SingletonSet is not supported – it should throw an exception
        try {
            set.add("first");
            fail("Adding to an empty SingletonSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }
    }

    @Test
    public void testSingletonSet() {
        // Create a SingletonSet that already contains one element
        SingletonSet<String> set = new SingletonSet<>("first");

        // Verify that size is 1 when the set is initialized with an element
        assertEquals("Size should be 1 for a SingletonSet with one element", 1, set.size());

        // The element should be present
        assertTrue("SingletonSet should contain the element it was created with", set.contains("first"));

        // Adding a second element is not supported – it should throw an exception
        try {
            set.add("second");
            fail("Adding a second element to a SingletonSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }

        // Size must remain 1
        assertEquals("Size should remain 1 after attempting to add a second element", 1, set.size());
    }
}
