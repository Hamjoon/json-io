package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_STest {

    @Test
    public void testGet() {
        // Test with a non‑null element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);
        assertEquals("Element at index 0 should be returned", element, list.get(0));

        // Test out‑of‑bounds positive index
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Test out‑of‑bounds negative index
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Test with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertNull("Element at index 0 should be null", nullList.get(0));
    }
}
