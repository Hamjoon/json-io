package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_get_15_SBTest {

    @Test
    public void testGet() {
        // Normal case: element is initialized and index is 0
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("hello", list.get(0));

        // Out‑of‑bounds index should throw IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 1"));
        }

        // Uninitialized SingletonList (no element supplied) should also throw
        SingletonList<String> emptyList = new SingletonList<>();
        try {
            emptyList.get(0);
            fail("Expected IndexOutOfBoundsException for uninitialized element");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 0"));
        }
    }
}
