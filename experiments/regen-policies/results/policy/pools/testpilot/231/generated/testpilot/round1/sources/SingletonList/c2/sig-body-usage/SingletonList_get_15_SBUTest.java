package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_SBUTest {

    @Test
    public void testGet() {
        // Normal case: element is initialized and index is 0
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("hello", list.get(0));

        // Index out of bounds: index != 0
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Uninitialized element: default constructor leaves element UNINITIALIZED
        SingletonList<String> emptyList = new SingletonList<>();
        try {
            emptyList.get(0);
            fail("Expected IndexOutOfBoundsException for uninitialized element");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
