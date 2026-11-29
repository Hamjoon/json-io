package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("alpha");

        // Removing the existing element should succeed and return true
        assertTrue("remove should return true for the present element", list.remove("alpha"));
        // After removal the list should be empty
        assertEquals("list should be empty after removal", 0, list.size());

        // Removing a non‑present element from an empty list should return false
        assertFalse("remove should return false when element is not present", list.remove("beta"));

        // Re‑populate the list with a new element to test null handling
        list = new SingletonList<>(null);
        // Removing null should succeed
        assertTrue("remove should return true when the stored element is null", list.remove(null));
        // List should be empty again
        assertEquals("list should be empty after removing null", 0, list.size());
    }
}
