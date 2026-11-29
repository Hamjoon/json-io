package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    /**
     * Verify that a SingletonSet created with an element reports size 1.
     */
    @Test
    public void testSizeWithElement() {
        // The SingletonSet constructor that takes an element should create a set of size 1
        SingletonSet<String> set = new SingletonSet<>("first");
        assertEquals("Size should be 1 for a set created with a single element", 1, set.size());

        // The element should be present
        assertTrue("Set should contain the element it was created with", set.contains("first"));
    }

    /**
     * Verify that attempting to add an element to a SingletonSet throws
     * UnsupportedOperationException, because the set is immutable.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddThrowsUnsupportedOperationException() {
        // Create an empty SingletonSet (if the implementation provides a no‑arg constructor)
        // If the implementation does not allow an empty set, this test will still be valid
        // because the add operation is defined to be unsupported regardless of state.
        SingletonSet<String> set = new SingletonSet<>();
        // This call must throw UnsupportedOperationException
        set.add("first");
    }

    /**
     * Verify that attempting to add a second, different element also throws
     * UnsupportedOperationException.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddDifferentElementThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        // Adding any element (same or different) must fail
        set.add("second");
    }

    /**
     * Verify that attempting to add the same element again also throws
     * UnsupportedOperationException.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddSameElementThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        // Adding the same element must also fail
        set.add("first");
    }
}
