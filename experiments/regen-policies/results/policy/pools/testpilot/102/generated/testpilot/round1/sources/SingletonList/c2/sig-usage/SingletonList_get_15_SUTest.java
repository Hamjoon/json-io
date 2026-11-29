package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_get_15_SUTest {

    @Test
    public void testGet() {
        // Create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("hello");

        // Verify that the element can be retrieved at index 0.
        assertThat(list.get(0), Matchers.equalTo("hello"));

        // Verify that accessing any index other than 0 throws IndexOutOfBoundsException.
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception.
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception.
        }
    }
}
