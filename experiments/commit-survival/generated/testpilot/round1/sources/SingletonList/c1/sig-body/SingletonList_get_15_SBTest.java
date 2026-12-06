package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_SBTest {

    @Test
    public void testGet() {
        // Normal case: element is initialized and index is 0
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("hello", list.get(0));

        // Out‑of‑bounds case: index > 0
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            assertTrue(e.getMessage().contains("Index: 1"));
        }

        // Out‑of‑bounds case: negative index
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            assertTrue(e.getMessage().contains("Index: -1"));
        }
    }
}
