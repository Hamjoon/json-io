package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Adding the first element should succeed and return true
        assertTrue("First add should return true", set.add("first"));
        // The set should now contain the added element
        assertTrue("Set should contain the first element", set.contains("first"));

        // Adding a second, different element should fail and return false
        assertFalse("Second add (different element) should return false", set.add("second"));
        // The original element must still be present
        assertTrue("Set should still contain the first element", set.contains("first"));
        // The second element must not be present
        assertFalse("Set should not contain the second element", set.contains("second"));

        // Adding the same element again should also return false (no change)
        assertFalse("Adding the same element again should return false", set.add("first"));
        // The set should still contain exactly one element
        assertEquals("Set size should remain 1", 1, set.size());
    }
}
