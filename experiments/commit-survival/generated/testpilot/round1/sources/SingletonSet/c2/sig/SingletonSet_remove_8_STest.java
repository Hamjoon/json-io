package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemove() {
        // create a singleton set containing the element "alpha"
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // remove the present element – should succeed
        assertTrue("remove should return true for the contained element", set.remove("alpha"));
        assertTrue("set should be empty after removal", set.isEmpty());
        assertEquals("size should be 0 after removal", 0, set.size());
        assertFalse("set should no longer contain the removed element", set.contains("alpha"));

        // trying to remove the same element again – should fail
        assertFalse("remove should return false when element is not present", set.remove("alpha"));

        // re‑populate the set for a negative‑case test
        set = new SingletonSet<>("beta");

        // attempt to remove a different element – should fail and leave the set unchanged
        assertFalse("remove should return false for a non‑matching element", set.remove("gamma"));
        assertFalse("set should still be non‑empty after failed removal", set.isEmpty());
        assertEquals("size should remain 1 after failed removal", 1, set.size());
        assertTrue("original element must still be present", set.contains("beta"));
    }
}
