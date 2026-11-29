package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("original");

        // Attempt to add another element at index 0 – this operation is not supported
        try {
            list.add(0, "new");
            fail("Expected UnsupportedOperationException when adding to SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that the list remains unchanged
        assertEquals("SingletonList should still contain exactly one element", 1, list.size());
        assertEquals("The original element must remain unchanged", "original", list.get(0));
    }
}
