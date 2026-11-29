package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testSingletonSetBehavior() {
        // Create a SingletonSet with a single element
        SingletonSet<String> set = new SingletonSet<>("first");

        // The set should contain exactly one element
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
        assertFalse(set.contains("second"));

        // Adding any element (including the existing one) must throw UnsupportedOperationException
        try {
            set.add("first");
            fail("Expected UnsupportedOperationException when adding to SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        try {
            set.add("second");
            fail("Expected UnsupportedOperationException when adding to SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // The set must remain unchanged after the failed add attempts
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
        assertFalse(set.contains("second"));
    }
}
