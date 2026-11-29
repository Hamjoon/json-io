package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClear() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("initial");

        // Verify initial state
        assertEquals("List should contain one element before clear", 1, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());
        assertEquals("initial", list.get(0));

        // Perform clear operation – should throw UnsupportedOperationException
        try {
            list.clear();
            fail("Expected UnsupportedOperationException when calling clear on SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that the list state is unchanged after the failed clear
        assertEquals("List should still contain one element after failed clear", 1, list.size());
        assertFalse("List should still not be empty after failed clear", list.isEmpty());
        assertEquals("initial", list.get(0));

        // Calling clear again should also throw UnsupportedOperationException
        try {
            list.clear();
            fail("Expected UnsupportedOperationException on second clear attempt");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Final verification of unchanged state
        assertEquals("List should remain unchanged after second clear attempt", 1, list.size());
        assertFalse("List should still report not empty after second clear attempt", list.isEmpty());
        assertEquals("initial", list.get(0));
    }
}
