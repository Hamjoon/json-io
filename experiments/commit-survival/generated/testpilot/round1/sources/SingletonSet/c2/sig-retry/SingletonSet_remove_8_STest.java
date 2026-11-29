package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemoveUnsupportedOperation() {
        // create a singleton set containing the element "alpha"
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // remove the present element – should throw UnsupportedOperationException
        try {
            set.remove("alpha");
            fail("Expected UnsupportedOperationException when removing the contained element");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // the set must remain unchanged
        assertFalse("set should still be non‑empty after failed removal", set.isEmpty());
        assertEquals("size should remain 1 after failed removal", 1, set.size());
        assertTrue("original element must still be present", set.contains("alpha"));

        // trying to remove a different element – should also throw UnsupportedOperationException
        try {
            set.remove("beta");
            fail("Expected UnsupportedOperationException when removing a non‑matching element");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // the set must still be unchanged
        assertFalse("set should still be non‑empty after second failed removal", set.isEmpty());
        assertEquals("size should still be 1 after second failed removal", 1, set.size());
        assertTrue("original element must still be present after second failed removal", set.contains("alpha"));
    }
}
