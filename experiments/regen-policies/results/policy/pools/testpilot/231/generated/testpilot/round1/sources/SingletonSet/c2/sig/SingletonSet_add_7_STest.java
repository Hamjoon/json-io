package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // The set should be empty initially
        assertTrue(set.isEmpty());

        // Adding the first element should succeed and change the set
        assertTrue(set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));

        // Adding the same element again should not change the set
        assertFalse(set.add("first"));
        assertEquals(1, set.size());

        // Adding a different element should also not change the set
        assertFalse(set.add("second"));
        assertEquals(1, set.size());

        // The set must still contain only the original element
        assertTrue(set.contains("first"));
        assertFalse(set.contains("second"));
    }
}
