package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemoveUnsupported() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("hello");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());

        // Attempt to remove the element at index 0 – should throw UnsupportedOperationException
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from a SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // The list should remain unchanged after the failed removal attempt
        assertEquals("Size should still be 1 after failed removal", 1, list.size());
        assertEquals("Element should still be present", "hello", list.get(0));

        // Removing with a negative index should also throw UnsupportedOperationException
        try {
            list.remove(-1);
            fail("Expected UnsupportedOperationException for negative index");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Removing with an out‑of‑bounds positive index should also throw UnsupportedOperationException
        try {
            list.remove(1);
            fail("Expected UnsupportedOperationException for out‑of‑bounds index");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
