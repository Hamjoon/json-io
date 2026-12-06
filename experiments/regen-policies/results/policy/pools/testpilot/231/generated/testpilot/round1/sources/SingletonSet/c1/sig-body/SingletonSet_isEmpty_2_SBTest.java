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

        // Removing the element should bring it back to the empty state.
        set.remove("first");
        assertTrue("Set after removing the element should be empty again", set.isEmpty());
    }
}
