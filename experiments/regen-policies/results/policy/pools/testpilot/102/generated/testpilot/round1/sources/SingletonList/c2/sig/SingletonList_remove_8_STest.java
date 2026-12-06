package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("alpha");

        // Verify initial state
        assertEquals("List should contain exactly one element initially", 1, list.size());
        assertTrue("List should contain the element 'alpha'", list.contains("alpha"));

        // Attempt to remove a non‑matching element
        boolean removedNonMatching = list.remove("beta");
        assertFalse("remove(Object) should return false for a non‑matching element", removedNonMatching);
        assertEquals("List size should remain unchanged after failed removal", 1, list.size());
        assertTrue("List should still contain the original element after failed removal", list.contains("alpha"));

        // Remove the matching element
        boolean removedMatching = list.remove("alpha");
        assertTrue("remove(Object) should return true when the element matches", removedMatching);
        assertEquals("List should be empty after successful removal", 0, list.size());
        assertFalse("List should no longer contain the removed element", list.contains("alpha"));

        // Subsequent removal attempts should fail
        assertFalse("Further remove calls on an empty list should return false", list.remove("alpha"));
        assertEquals("List size should stay at zero after further removals", 0, list.size());
    }
}
