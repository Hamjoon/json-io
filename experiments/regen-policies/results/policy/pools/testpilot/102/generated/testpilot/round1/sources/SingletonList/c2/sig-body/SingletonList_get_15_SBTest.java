package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_SBTest {

    @Test
    public void testGet() {
        // 1. When the list has not been initialized, get(0) must throw IndexOutOfBoundsException
        SingletonList<String> emptyList = new SingletonList<>();
        try {
            emptyList.get(0);
            fail("Expected IndexOutOfBoundsException for uninitialized element");
        } catch (IndexOutOfBoundsException e) {
            assertEquals("Index: 0", e.getMessage());
        }

        // 2. Normal case – a list created with an element returns that element at index 0
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("hello", list.get(0));

        // 3. Any index other than 0 must throw IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            assertEquals("Index: 1", e.getMessage());
        }
    }
}
