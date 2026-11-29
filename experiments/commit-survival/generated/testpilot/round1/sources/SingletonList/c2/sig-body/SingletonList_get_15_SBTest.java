package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_get_15_SBTest {

    @Test
    public void testGet() {
        // Normal case: index 0 returns the stored element
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("hello", list.get(0));

        // Out‑of‑bounds case: any index other than 0 must throw IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // Verify that the exception message contains the offending index
            assertThat(e.getMessage(), Matchers.containsString("Index: 1"));
        }

        // Another out‑of‑bounds case: negative index
        try {
            list.get(-5);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: -5"));
        }
    }
}
