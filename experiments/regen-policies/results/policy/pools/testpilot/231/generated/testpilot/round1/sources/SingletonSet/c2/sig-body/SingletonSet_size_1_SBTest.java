package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Verify that size is 0 when the set is uninitialized
        assertEquals("Size should be 0 for an uninitialized SingletonSet", 0, set.size());

        // Add a single element and verify size becomes 1
        boolean added = set.add("first");
        assertTrue("Adding a new element should return true", added);
        assertEquals("Size should be 1 after adding an element", 1, set.size());

        // Attempt to add a second element; size must stay 1
        boolean addedSecond = set.add("second");
        assertFalse("Adding a second element should return false", addedSecond);
        assertEquals("Size should remain 1 after attempting to add a second element", 1, set.size());
    }
}
