package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemoveUnsupported() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());

        // Removing the only element is not supported – expect UnsupportedOperationException
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from a SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected exception
        }

        // Verify the list is unchanged after the failed removal
        assertEquals("Size should remain 1 after failed removal", 1, list.size());
        assertEquals("Element should still be present", "element", list.get(0));
    }

    @Test
    public void testRemoveInvalidIndex() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Removing with an out‑of‑range index should throw IndexOutOfBoundsException
        try {
            list.remove(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected exception
        }

        // Also verify that negative indices are rejected
        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected exception
        }
    }
}
