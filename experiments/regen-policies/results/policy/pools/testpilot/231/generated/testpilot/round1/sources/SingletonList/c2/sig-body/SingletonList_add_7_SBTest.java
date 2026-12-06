package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // First add should succeed and return true
        assertTrue("First add should return true", list.add("first"));

        // The element should now be stored and retrievable via get(0)
        assertEquals("Stored element should be 'first'", "first", list.get(0));

        // Adding a second element must throw UnsupportedOperationException
        try {
            list.add("second");
            fail("Adding a second element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }
    }
}
