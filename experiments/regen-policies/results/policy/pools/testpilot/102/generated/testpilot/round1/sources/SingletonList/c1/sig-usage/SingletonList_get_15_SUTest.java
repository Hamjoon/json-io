package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_get_15_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a SingletonList with a known element
        String expected = "singleton-element";
        SingletonList<String> list = new SingletonList<>(expected);

        // Act & Assert: valid index returns the element
        assertEquals("get(0) should return the stored element", expected, list.get(0));

        // Act & Assert: out‑of‑range positive index throws IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Act & Assert: negative index throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
