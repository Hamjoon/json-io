package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClearThrowsUnsupportedOperationException() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify initial state
        assertEquals("List should contain one element initially", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());
        assertEquals("Initial element should be retrievable", "element", list.get(0));

        // Attempt to clear the list – should throw UnsupportedOperationException
        try {
            list.clear();
            fail("Expected UnsupportedOperationException when calling clear on SingletonList");
        } catch (UnsupportedOperationException ignored) {
            // expected behavior
        }

        // Verify that the list remains unchanged after the failed clear attempt
        assertEquals("List should still contain one element after failed clear", 1, list.size());
        assertFalse("List should still not be empty after failed clear", list.isEmpty());
        assertEquals("Element should still be retrievable after failed clear", "element", list.get(0));
    }
}
