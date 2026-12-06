package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemoveUnsupportedOperation() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals("Initial size should be 1", 1, list.size());

        // Attempt to remove the existing element – should throw UnsupportedOperationException
        try {
            list.remove("foo");
            fail("Expected UnsupportedOperationException when removing from a SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // Size must remain unchanged
        assertEquals("Size should still be 1 after failed removal attempt", 1, list.size());

        // Attempt to remove a non‑matching element – should also throw UnsupportedOperationException
        try {
            list.remove("bar");
            fail("Expected UnsupportedOperationException when removing a non‑present element from a SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // Size must still be unchanged
        assertEquals("Size should still be 1 after second failed removal attempt", 1, list.size());
    }
}
