package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClear() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("initial");

        // Verify initial state
        assertEquals("List should contain one element initially", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());
        assertEquals("initial", list.get(0));

        // Clear the list
        list.clear();

        // Verify that the list is now empty
        assertTrue("List should be empty after clear()", list.isEmpty());
        assertEquals("Size should be zero after clear()", 0, list.size());

        // Accessing any index should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after clear()");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Iterator should have no elements
        assertFalse("Iterator should have no elements after clear()", list.iterator().hasNext());
    }
}
