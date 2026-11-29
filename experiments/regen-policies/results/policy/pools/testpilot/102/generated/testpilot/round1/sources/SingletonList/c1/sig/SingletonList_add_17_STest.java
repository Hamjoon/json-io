package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("initial");

        // Attempt to add another element at index 0 and verify that it throws
        try {
            list.add(0, "new");
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Expected exception – the list is immutable in size
        }

        // Verify that the list remains unchanged
        assertEquals(1, list.size());
        assertEquals("initial", list.get(0));
    }
}
