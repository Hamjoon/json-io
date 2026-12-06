package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // First add should succeed and return true
        boolean firstAddResult = set.add("first");
        assertTrue("First add should return true", firstAddResult);

        // Adding a second element must throw UnsupportedOperationException
        try {
            set.add("second");
            fail("Adding a second element should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add item to singleton set", e.getMessage());
        }
    }
}
