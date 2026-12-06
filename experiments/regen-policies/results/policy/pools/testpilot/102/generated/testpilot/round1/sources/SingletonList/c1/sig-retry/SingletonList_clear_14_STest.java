package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClearUnsupportedOperation() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("first");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());
        assertEquals("Element should be retrievable before clear", "first", list.get(0));

        // Attempt to clear the list – should throw UnsupportedOperationException
        try {
            list.clear();
            fail("Expected UnsupportedOperationException when calling clear on SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that the list state is unchanged after the failed clear attempt
        assertEquals("Size should remain 1 after failed clear", 1, list.size());
        assertFalse("List should still not be empty after failed clear", list.isEmpty());
        assertEquals("Element should still be retrievable after failed clear", "first", list.get(0));
    }
}
