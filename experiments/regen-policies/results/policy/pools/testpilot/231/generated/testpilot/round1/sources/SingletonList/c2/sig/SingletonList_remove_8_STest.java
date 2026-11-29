package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList containing a single element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Removing the exact element should succeed
        boolean removed = list.remove(element);
        assertTrue("remove should return true for matching element", removed);
        assertEquals("List should be empty after successful removal", 0, list.size());
        assertTrue("List should report empty after removal", list.isEmpty());

        // Create another list for the negative case
        SingletonList<String> list2 = new SingletonList<>(element);

        // Attempt to remove a non‑matching element; should fail and leave list unchanged
        boolean notRemoved = list2.remove("different");
        assertFalse("remove should return false for non‑matching element", notRemoved);
        assertEquals("List size should remain 1 after failed removal", 1, list2.size());
        assertEquals("The original element should still be present", element, list2.get(0));
    }
}
