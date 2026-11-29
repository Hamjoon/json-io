package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // Adding the first element should succeed and return true
        boolean firstAddResult = list.add("first");
        assertTrue("First add should return true", firstAddResult);
        assertEquals("Element should be stored at index 0", "first", list.get(0));

        // Adding a second element must fail with UnsupportedOperationException
        try {
            list.add("second");
            fail("Adding a second element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }
    }
}
