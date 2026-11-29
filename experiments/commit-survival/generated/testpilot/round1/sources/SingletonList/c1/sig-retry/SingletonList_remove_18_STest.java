package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemoveUnsupportedOnNonEmptyList() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Attempting to remove the element should throw UnsupportedOperationException
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from a non‑empty SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // The list should still contain the original element
        assertEquals(1, list.size());
        assertEquals("element", list.get(0));
    }

    @Test
    public void testRemoveUnsupportedOnEmptyList() {
        // Create a SingletonList and remove the element via reflection to simulate an empty list
        // (SingletonList does not provide a way to become empty, so we test removal directly)
        SingletonList<Integer> intList = new SingletonList<>(42);

        // Removing any index should still throw UnsupportedOperationException
        try {
            intList.remove(0);
            fail("Expected UnsupportedOperationException when removing from a SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        try {
            intList.remove(1);
            fail("Expected UnsupportedOperationException for out‑of‑range index on a SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }
}
