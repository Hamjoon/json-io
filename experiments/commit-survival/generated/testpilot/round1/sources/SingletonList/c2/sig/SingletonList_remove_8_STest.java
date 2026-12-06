package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Verify initial state
        assertEquals("List should contain one element initially", 1, list.size());
        assertEquals("First element should be the one we added", "element", list.get(0));

        // Removing the existing element should succeed and leave the list empty
        assertTrue("remove(Object) should return true for the present element", list.remove("element"));
        assertEquals("List should be empty after removal", 0, list.size());

        // Subsequent removal attempts should fail
        assertFalse("remove(Object) should return false when the list is already empty", list.remove("element"));
        assertFalse("remove(Object) should return false for a non‑present element", list.remove("nonexistent"));

        // Accessing any index should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing an empty SingletonList");
        } catch (IndexOutOfBoundsException ignored) {
            // Expected exception
        }

        // Verify that a new list does not remove a different object
        SingletonList<String> another = new SingletonList<>("another");
        assertFalse("remove(Object) should return false for a different object", another.remove("different"));
        assertEquals("List should still contain its original element", 1, another.size());
        assertEquals("Original element should remain unchanged", "another", another.get(0));
    }
}
