package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClear() {
        // Create a non‑empty SingletonSet using the element constructor
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Verify the set is initially populated
        assertEquals("Set should contain one element before clear", 1, set.size());
        assertTrue("Set should report not empty before clear", !set.isEmpty());
        assertTrue("Set should contain the inserted element before clear", set.contains("alpha"));
        assertTrue("Iterator should have a next element before clear", set.iterator().hasNext());

        // Clear the set
        set.clear();

        // Verify the set is now empty
        assertEquals("Set should be empty after clear", 0, set.size());
        assertTrue("Set should report empty after clear", set.isEmpty());
        assertFalse("Set should not contain the element after clear", set.contains("alpha"));
        assertFalse("Iterator should have no next element after clear", set.iterator().hasNext());

        // Also verify that calling clear on an already empty set does not cause errors
        SingletonSet<String> emptySet = new SingletonSet<>();
        emptySet.clear(); // should be a no‑op
        assertEquals("Empty set should remain empty after clear", 0, emptySet.size());
        assertTrue("Empty set should still report empty after clear", emptySet.isEmpty());
    }
}
