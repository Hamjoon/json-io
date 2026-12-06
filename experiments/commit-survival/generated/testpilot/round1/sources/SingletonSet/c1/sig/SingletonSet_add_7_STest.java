package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAdd() {
        // Test adding to an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("First add should succeed", set.add("first"));
        assertTrue("Set should contain the added element", set.contains("first"));
        assertEquals("Size should be 1 after first add", 1, set.size());

        // Adding the same element again should not change the set
        assertFalse("Adding duplicate element should return false", set.add("first"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());
        assertTrue("Set should still contain the original element", set.contains("first"));

        // Adding a different element should also be rejected
        assertFalse("Adding a different element to a full SingletonSet should return false", set.add("second"));
        assertFalse("Set should not contain the second element", set.contains("second"));
        assertEquals("Size should still be 1", 1, set.size());

        // Test behavior with null values
        SingletonSet<Object> nullSet = new SingletonSet<>();
        assertTrue("Adding null to an empty set should succeed", nullSet.add(null));
        assertTrue("Set should contain null after adding", nullSet.contains(null));
        assertEquals("Size should be 1 after adding null", 1, nullSet.size());

        // Adding null again should be rejected
        assertFalse("Adding null again should return false", nullSet.add(null));
        assertEquals("Size should remain 1 after duplicate null add", 1, nullSet.size());

        // Adding a non‑null element to a set that already holds null should be rejected
        assertFalse("Adding a non‑null element to a set holding null should return false", nullSet.add("notNull"));
        assertFalse("Set should not contain the non‑null element", nullSet.contains("notNull"));
        assertTrue("Set should still contain null", nullSet.contains(null));
    }
}
