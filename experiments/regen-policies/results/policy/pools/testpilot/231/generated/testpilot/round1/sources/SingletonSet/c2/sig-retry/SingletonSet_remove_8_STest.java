package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemoveUnsupportedOperation() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Verify initial state
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));

        // Attempt to remove the existing element – should throw UnsupportedOperationException
        try {
            set.remove("alpha");
            fail("Expected UnsupportedOperationException when removing from SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // The set should remain unchanged
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));

        // Attempt to remove a non‑present element – should also throw UnsupportedOperationException
        try {
            set.remove("beta");
            fail("Expected UnsupportedOperationException when removing a non‑present element from SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // The set should still be unchanged
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));
    }

    @Test
    public void testAddUnsupportedOperation() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Verify initial state
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));

        // Attempt to add another element – should throw UnsupportedOperationException
        try {
            set.add("gamma");
            fail("Expected UnsupportedOperationException when adding to SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // The set should remain unchanged
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));
        assertFalse(set.contains("gamma"));
    }
}
