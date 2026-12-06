package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());

        // Remove the element at index 0
        String removed = list.remove(0);

        // Verify the removed element is correct
        assertEquals("Removed element should be the original one", "element", removed);

        // Verify list is now empty
        assertEquals("Size after removal should be 0", 0, list.size());
        assertTrue("List should be empty after removal", list.isEmpty());

        // Attempting to remove again should throw IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty SingletonList");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
