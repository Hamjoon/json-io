package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Initially it should be empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add an element – now it must not be empty
        set.add("element");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Note: SingletonSet does not support removal of its element.
        // The removal behavior is verified in a separate test that expects an exception.
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        // Create a SingletonSet and add an element
        SingletonSet<String> set = new SingletonSet<>();
        set.add("element");

        // Attempt to remove the element – should throw UnsupportedOperationException
        set.remove("element");
    }
}
