package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_STest {

    @Test
    public void testGet() {
        // Create a SingletonList with a known element
        SingletonList<String> list = new SingletonList<>("hello");

        // Verify that the element can be retrieved at index 0
        assertEquals("hello", list.get(0));

        // Verify that accessing any index other than 0 throws IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
