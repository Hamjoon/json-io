package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("hello");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());

        // Remove the element at index 0
        String removed = list.remove(0);
        assertEquals("Removed element should be the original one", "hello", removed);

        // After removal the list should be empty
        assertEquals("Size after removal should be 0", 0, list.size());

        // Removing again should throw IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty SingletonList");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Removing with a negative index should also throw IndexOutOfBoundsException
        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
