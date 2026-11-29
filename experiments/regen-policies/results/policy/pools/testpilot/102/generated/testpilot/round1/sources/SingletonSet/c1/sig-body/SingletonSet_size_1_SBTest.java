package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Verify that the size is 0 when the set is uninitialized
        assertEquals("Size should be 0 when uninitialized", 0, set.size());

        // Add a single element
        boolean firstAdd = set.add("first");
        assertTrue("First element should be added successfully", firstAdd);
        assertEquals("Size should be 1 after adding an element", 1, set.size());

        // Attempt to add a second element (should not be allowed)
        boolean secondAdd = set.add("second");
        assertFalse("Second element should not be added to a singleton set", secondAdd);
        assertEquals("Size should remain 1 after attempting a second add", 1, set.size());
    }
}
