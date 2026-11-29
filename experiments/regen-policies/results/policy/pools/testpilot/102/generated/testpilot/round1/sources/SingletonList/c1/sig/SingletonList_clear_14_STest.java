package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClear() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("first");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());
        assertEquals("Element should be retrievable before clear", "first", list.get(0));

        // Clear the list
        list.clear();

        // Verify state after clear
        assertEquals("Size after clear should be 0", 0, list.size());
        assertTrue("List should be empty after clear", list.isEmpty());

        // Accessing any index should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing element after clear");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Calling clear again should leave the list unchanged (still empty)
        list.clear();
        assertEquals("Size should remain 0 after second clear", 0, list.size());
        assertTrue("List should still be empty after second clear", list.isEmpty());
    }
}
