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
        assertEquals("Set size should be 1 after first add", 1, set.size());
        assertTrue("Set should contain the added element", set.contains("first"));

        // Adding the same element again should not change the set and return false
        assertFalse("Adding the same element again should return false", set.add("first"));
        assertEquals("Set size should remain 1 after duplicate add", 1, set.size());
        assertTrue("Set should still contain the original element", set.contains("first"));

        // Adding a different element should also fail (singleton can hold only one element)
        assertFalse("Adding a different element should return false", set.add("second"));
        assertEquals("Set size should still be 1 after attempting to add a different element", 1, set.size());
        assertTrue("Set should still contain the original element after failed add", set.contains("first"));
        assertFalse("Set should not contain the second element", set.contains("second"));
    }
}
