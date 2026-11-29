package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Verify initial state
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));

        // Remove the existing element – should succeed
        boolean removed = set.remove("alpha");
        assertTrue("remove should return true for the present element", removed);
        assertEquals("Set should be empty after removal", 0, set.size());
        assertFalse("Set should no longer contain the removed element", set.contains("alpha"));

        // Attempt to remove a non‑present element – should fail
        boolean notRemoved = set.remove("beta");
        assertFalse("remove should return false when element is absent", notRemoved);
        assertEquals("Set size should remain 0 after failed removal", 0, set.size());

        // Re‑add an element to ensure the set can be reused
        set.add("gamma");
        assertEquals(1, set.size());
        assertTrue(set.contains("gamma"));

        // Removing a different element should still return false
        assertFalse(set.remove("delta"));
        assertEquals(1, set.size());
        assertTrue(set.contains("gamma"));
    }
}
