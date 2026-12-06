package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClear() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("element");

        // Verify the set is initially non‑empty and contains the element
        assertFalse("Set should not be empty before clear()", set.isEmpty());
        assertEquals("Set should have size 1 before clear()", 1, set.size());
        assertTrue("Set should contain the element before clear()", set.contains("element"));

        // Perform the clear operation
        set.clear();

        // After clear the set must be empty
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Set size should be 0 after clear()", 0, set.size());
        assertFalse("Set should not contain the element after clear()", set.contains("element"));

        // The iterator must have no elements
        assertFalse("Iterator should have no next element after clear()", set.iterator().hasNext());

        // Calling clear again must not throw and must leave the set empty
        set.clear();
        assertTrue("Set should remain empty after second clear()", set.isEmpty());
        assertEquals("Set size should remain 0 after second clear()", 0, set.size());
    }
}
