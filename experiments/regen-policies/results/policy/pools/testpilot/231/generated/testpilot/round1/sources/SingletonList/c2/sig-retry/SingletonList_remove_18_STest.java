package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemoveUnsupportedOperation() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());
        assertEquals("Element at index 0 should be the original one", "element", list.get(0));

        // Attempt to remove the element at index 0 – should throw UnsupportedOperationException
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from a SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that the list state has not changed
        assertEquals("Size should remain 1 after failed removal", 1, list.size());
        assertFalse("List should still not be empty after failed removal", list.isEmpty());
        assertEquals("Element should still be present after failed removal", "element", list.get(0));

        // Attempting to remove with an out‑of‑range index should also throw UnsupportedOperationException
        try {
            list.remove(1);
            fail("Expected UnsupportedOperationException when removing with an invalid index");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
