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
        boolean firstAddResult = set.add("first");
        assertTrue("First add should return true", firstAddResult);

        // Second addition must fail with UnsupportedOperationException
        try {
            set.add("second");
            fail("Expected UnsupportedOperationException when adding a second element");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add item to singleton set", e.getMessage());
        }
    }
}
