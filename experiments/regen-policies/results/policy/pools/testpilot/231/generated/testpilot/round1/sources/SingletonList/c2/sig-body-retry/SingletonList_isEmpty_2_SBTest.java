package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SingletonList using the default constructor.
        SingletonList<Object> emptyList = new SingletonList<>();
        // The list should report being empty.
        assertTrue("A newly created SingletonList must be empty", emptyList.isEmpty());

        // Add a single element to the list.
        emptyList.add("test-element");
        // After adding an element, the list must no longer be empty.
        assertFalse("SingletonList should not be empty after adding an element", emptyList.isEmpty());

        // SingletonList does not support clear(); verify that the expected exception is thrown.
        try {
            emptyList.clear();
            fail("Expected UnsupportedOperationException when calling clear() on SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected path – do nothing
        }

        // Verify that the list is still not empty after the failed clear attempt.
        assertFalse("SingletonList should still contain the element after failed clear()", emptyList.isEmpty());

        // Remove the element using remove(Object) which is supported.
        assertTrue("Removing the existing element should succeed", emptyList.remove("test-element"));
        // After removal, the list must be empty again.
        assertTrue("SingletonList should be empty after removing its sole element", emptyList.isEmpty());
    }
}
