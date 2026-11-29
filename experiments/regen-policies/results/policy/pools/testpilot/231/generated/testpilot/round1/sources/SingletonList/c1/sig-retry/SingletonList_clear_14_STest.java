package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClearUnsupported() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("initial");

        // Verify initial state
        assertEquals("List should contain one element initially", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());
        assertEquals("initial", list.get(0));

        // Attempt to clear the list – should throw UnsupportedOperationException
        try {
            list.clear();
            fail("Expected UnsupportedOperationException when calling clear() on SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that the list is unchanged after the failed clear attempt
        assertFalse("List should still not be empty after failed clear()", list.isEmpty());
        assertEquals("Size should remain 1 after failed clear()", 1, list.size());
        assertEquals("initial", list.get(0));

        // Iterator should still contain the single element
        assertTrue("Iterator should have an element after failed clear()", list.iterator().hasNext());
        assertEquals("Iterator should return the original element", "initial", list.iterator().next());
        assertFalse("Iterator should have no further elements", list.iterator().hasNext());
    }
}
