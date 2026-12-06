package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // Adding the first element should succeed and return true
        assertTrue("First add should return true", list.add("first"));
        assertEquals("List size should be 1 after first add", 1, list.size());
        assertEquals("Element at index 0 should be the one added", "first", list.get(0));

        // Adding a second element is not allowed – the implementation throws UnsupportedOperationException
        try {
            list.add("second");
            fail("Adding a second element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path – nothing to do
        }

        // The list should still contain only the original element
        assertEquals("List size should remain 1 after failed add", 1, list.size());
        assertEquals("Element at index 0 should remain unchanged", "first", list.get(0));
    }
}
