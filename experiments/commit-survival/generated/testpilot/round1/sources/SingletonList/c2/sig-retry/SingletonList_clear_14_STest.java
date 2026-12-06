package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClearUnsupported() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify the list initially contains the element
        assertEquals("Initial size should be 1", 1, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());
        assertEquals("Element should be retrievable before clear", "element", list.get(0));

        // Attempt to clear the list – should throw UnsupportedOperationException
        try {
            list.clear();
            fail("Expected UnsupportedOperationException when calling clear()");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }

        // The list must remain unchanged after the failed clear attempt
        assertEquals("Size should still be 1 after failed clear", 1, list.size());
        assertFalse("List should still not be empty after failed clear", list.isEmpty());
        assertEquals("Element should still be retrievable after failed clear", "element", list.get(0));

        // The iterator should still return the single element
        assertTrue("Iterator should have a next element", list.iterator().hasNext());
        assertEquals("Iterator should return the original element", "element", list.iterator().next());
    }
}
