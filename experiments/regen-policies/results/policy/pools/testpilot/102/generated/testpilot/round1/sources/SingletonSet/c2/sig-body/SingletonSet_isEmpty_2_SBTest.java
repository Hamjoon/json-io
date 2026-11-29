package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a new, empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Verify that a freshly created set reports as empty
        assertTrue("New SingletonSet should be empty", set.isEmpty());

        // Add a single element and verify that the set is no longer empty
        set.add("testElement");
        assertFalse("SingletonSet with an element should not be empty", set.isEmpty());

        // Remove the element and verify that the set returns to the empty state
        set.remove("testElement");
        assertTrue("SingletonSet after removal should be empty", set.isEmpty());
    }
}
