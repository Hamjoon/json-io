package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_clear_14_STest {

    @Test
    public void testClear() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify initial state
        assertEquals("List should contain one element initially", 1, list.size());
        assertFalse("List should not be empty initially", list.isEmpty());
        assertEquals("Initial element should be retrievable", "element", list.get(0));

        // Clear the list
        list.clear();

        // Verify state after clear
        assertEquals("List should be empty after clear", 0, list.size());
        assertTrue("List should report empty after clear", list.isEmpty());

        // Accessing any index should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after clear");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Calling clear again should have no adverse effect
        list.clear();
        assertEquals("List should remain empty after second clear", 0, list.size());
        assertTrue("List should still report empty after second clear", list.isEmpty());
    }
}
