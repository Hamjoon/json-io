package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClear() {
        // Create an empty SingletonSet and verify its initial state
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a single element and verify the set reflects the addition
        boolean added = set.add("element");
        assertTrue("add() should return true for a new element", added);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());
        assertEquals("Size should be 1 after adding an element", 1, set.size());
        assertTrue("Set should contain the added element", set.contains("element"));
        assertTrue("Iterator should have a next element", set.iterator().hasNext());

        // Clear the set and verify it is empty again
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
        assertFalse("Set should not contain the previously added element after clear()", set.contains("element"));
        assertFalse("Iterator should have no elements after clear()", set.iterator().hasNext());

        // Calling clear() on an already empty set should not cause any issues
        set.clear(); // should be a no‑op
        assertTrue("Set should remain empty after a second clear()", set.isEmpty());
        assertEquals("Size should remain 0 after a second clear()", 0, set.size());
    }
}
