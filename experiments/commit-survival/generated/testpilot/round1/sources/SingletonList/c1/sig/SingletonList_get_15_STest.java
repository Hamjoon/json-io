package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_get_15_STest {

    @Test
    public void testGet() {
        // Create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("element");

        // Valid index should return the stored element.
        assertEquals("element", list.get(0));

        // Index greater than 0 must throw IndexOutOfBoundsException.
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception.
        }

        // Negative index must also throw IndexOutOfBoundsException.
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception.
        }
    }
}
