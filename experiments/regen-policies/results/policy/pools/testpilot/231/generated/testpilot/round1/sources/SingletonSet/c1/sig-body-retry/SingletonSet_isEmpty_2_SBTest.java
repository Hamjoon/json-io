package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A newly created SingletonSet should be empty.
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("Newly created set should be empty", set.isEmpty());

        // After adding an element it must report non‑empty.
        set.add("first");
        assertFalse("Set after adding an element should not be empty", set.isEmpty());

        // Removing the element is not supported – verify that the correct exception is thrown.
        try {
            set.remove("first");
            fail("Expected UnsupportedOperationException when trying to remove an element from SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // The set should still contain the element after the failed removal attempt.
        assertFalse("Set should still be non‑empty after failed removal", set.isEmpty());
    }
}
