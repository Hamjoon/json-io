package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testInitialState() {
        // SingletonSet is immutable – it must be created with the element already present
        SingletonSet<String> set = new SingletonSet<>("first");

        assertEquals("Size should be 1 after construction", 1, set.size());
        assertTrue("Set should contain the element supplied to the constructor", set.contains("first"));
    }

    @Test
    public void testAddThrowsUnsupportedOperationException() {
        SingletonSet<String> set = new SingletonSet<>("first");

        // Adding any element (even the same one) is not supported and must throw
        try {
            set.add("second");
            fail("Adding a different element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }

        try {
            set.add("first");
            fail("Adding the same element should also throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }
    }
}
