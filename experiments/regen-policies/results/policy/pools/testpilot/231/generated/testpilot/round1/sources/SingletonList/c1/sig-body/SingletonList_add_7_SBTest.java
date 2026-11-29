package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh SingletonList instance
        SingletonList<String> list = new SingletonList<>();

        // First add should succeed and return true
        boolean added = list.add("first");
        assertTrue("First add should return true", added);

        // Second add must throw UnsupportedOperationException
        try {
            list.add("second");
            fail("Second add should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
