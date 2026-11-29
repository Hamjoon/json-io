package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testSizeAndContents() {
        // Create a SingletonSet with a single element
        SingletonSet<String> set = new SingletonSet<>("first");

        // Verify that the size is 1
        assertEquals("Size should be 1 when initialized with an element", 1, set.size());

        // Verify that the set contains the element we added
        assertTrue("Set should contain the element it was initialized with", set.contains("first"));

        // Verify that the set does not contain a different element
        assertFalse("Set should not contain an element it was not initialized with", set.contains("second"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddThrowsException() {
        // Create a SingletonSet with a single element
        SingletonSet<String> set = new SingletonSet<>("first");

        // Attempt to add a second element – should throw UnsupportedOperationException
        set.add("second");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrowsException() {
        // Create a SingletonSet with a single element
        SingletonSet<String> set = new SingletonSet<>("first");

        // Attempt to remove the element – should throw UnsupportedOperationException
        set.remove("first");
    }
}
