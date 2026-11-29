package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_STest {

    @Test
    public void testGet() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("hello");

        // Valid index should return the stored element
        assertEquals("hello", list.get(0));

        // Negative index must throw IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Index greater than 0 must also throw IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
