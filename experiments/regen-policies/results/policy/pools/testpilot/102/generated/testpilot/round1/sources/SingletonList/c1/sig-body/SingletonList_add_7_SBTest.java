package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // First add should succeed and return true
        boolean firstAddResult = list.add("first");
        assertTrue("First add should return true", firstAddResult);

        // Second add should throw UnsupportedOperationException
        try {
            list.add("second");
            fail("Second add should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected exception – verify the message is as expected
            assertEquals("Cannot add item to singleton list", e.getMessage());
        }
    }
}
