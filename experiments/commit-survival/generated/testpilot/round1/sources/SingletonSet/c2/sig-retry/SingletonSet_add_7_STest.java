package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAddThrowsUnsupportedOperationException() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // Attempting to add any element should throw UnsupportedOperationException
        try {
            set.add("first");
            fail("Expected UnsupportedOperationException when adding to a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // The set should remain empty after the failed add attempt
        assertEquals("Set size should remain 0 after failed add", 0, set.size());
        assertFalse("Set should not contain the attempted element", set.contains("first"));
    }
}
