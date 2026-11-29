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

        // Remove the element – it should become empty again
        set.remove("element");
        assertTrue("Set should be empty after removing the element", set.isEmpty());
    }
}
