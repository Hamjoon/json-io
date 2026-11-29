package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // First addition should succeed and return true
        boolean firstResult = set.add("first");
        assertTrue("Adding the first element should return true", firstResult);

        // Adding a second element must throw UnsupportedOperationException
        try {
            set.add("second");
            fail("Adding a second element should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected path – test passes
            assertEquals("Cannot add item to singleton set", expected.getMessage());
        }
    }
}
