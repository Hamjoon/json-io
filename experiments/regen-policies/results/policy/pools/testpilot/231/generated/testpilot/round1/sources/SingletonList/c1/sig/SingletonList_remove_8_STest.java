package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals("Initial size should be 1", 1, list.size());

        // Remove the existing element – should succeed
        boolean removed = list.remove("foo");
        assertTrue("remove(Object) should return true for the present element", removed);
        assertEquals("Size should be 0 after removal", 0, list.size());

        // Removing again should return false because the list is now empty
        assertFalse("remove(Object) on an empty list should return false", list.remove("foo"));

        // Verify that a non‑matching element does not affect the list
        SingletonList<String> list2 = new SingletonList<>("bar");
        assertEquals("Initial size of second list should be 1", 1, list2.size());
        boolean notRemoved = list2.remove("baz");
        assertFalse("remove(Object) should return false for a non‑present element", notRemoved);
        assertEquals("Size should remain 1 when removal fails", 1, list2.size());
    }
}
