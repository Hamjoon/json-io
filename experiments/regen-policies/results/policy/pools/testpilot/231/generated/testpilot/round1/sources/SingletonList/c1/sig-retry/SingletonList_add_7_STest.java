package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<Integer> list = new SingletonList<>();

        // Adding the first element should succeed
        boolean added = list.add(42);
        assertTrue("add should return true for the first element", added);
        assertEquals("size should be 1 after adding one element", 1, list.size());
        assertEquals("the stored element should be the one that was added", Integer.valueOf(42), list.get(0));

        // Adding a second element should fail – the implementation throws
        // an UnsupportedOperationException because the list can hold only a single element.
        try {
            list.add(99);
            fail("Adding a second element should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected path – verify the message contains something indicative (optional)
            assertTrue("Exception message should mention singleton",
                    e.getMessage() != null && e.getMessage().toLowerCase().contains("singleton"));
        }

        // Ensure the original element is still present and unchanged
        assertEquals("size should remain 1 after failed add", 1, list.size());
        assertEquals("original element should remain unchanged", Integer.valueOf(42), list.get(0));
    }
}
