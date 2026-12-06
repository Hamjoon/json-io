package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("original");

        // Verify the initial state.
        assertEquals(1, list.size());
        assertEquals("original", list.get(0));

        // Attempt to add a new element at index 0 and expect an UnsupportedOperationException.
        try {
            list.add(0, "newElement");
            fail("Expected UnsupportedOperationException to be thrown when adding to SingletonList");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – nothing to do.
        }

        // The list should remain unchanged after the failed add operation.
        assertEquals(1, list.size());
        assertEquals("original", list.get(0));
    }
}
