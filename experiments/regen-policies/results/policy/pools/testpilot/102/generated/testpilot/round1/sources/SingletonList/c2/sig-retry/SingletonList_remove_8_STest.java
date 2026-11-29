package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemoveUnsupportedOperations() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("alpha");

        // Verify initial state
        assertEquals("List should contain exactly one element initially", 1, list.size());
        assertTrue("List should contain the element 'alpha'", list.contains("alpha"));

        // Attempt to remove a non‑matching element – should throw UnsupportedOperationException
        try {
            list.remove("beta");
            fail("Expected UnsupportedOperationException when removing a non‑matching element");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // State must be unchanged after the failed removal attempt
        assertEquals("List size should remain unchanged after failed removal", 1, list.size());
        assertTrue("List should still contain the original element after failed removal", list.contains("alpha"));

        // Attempt to remove the matching element – should also throw UnsupportedOperationException
        try {
            list.remove("alpha");
            fail("Expected UnsupportedOperationException when removing the matching element");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // List must still be unchanged
        assertEquals("List size should remain unchanged after attempted removal of the sole element", 1, list.size());
        assertTrue("List should still contain the element after attempted removal", list.contains("alpha"));
    }
}
