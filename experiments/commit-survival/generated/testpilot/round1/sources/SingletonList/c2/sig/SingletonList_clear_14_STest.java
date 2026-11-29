package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClear() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify the list initially contains the element
        assertEquals("Initial size should be 1", 1, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());
        assertEquals("Element should be retrievable before clear", "element", list.get(0));

        // Clear the list
        list.clear();

        // After clear the list must be empty
        assertEquals("Size after clear should be 0", 0, list.size());
        assertTrue("List should be empty after clear", list.isEmpty());

        // Accessing any index should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after clear");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // The iterator should have no elements
        assertFalse("Iterator should have no next element after clear", list.iterator().hasNext());
    }
}
