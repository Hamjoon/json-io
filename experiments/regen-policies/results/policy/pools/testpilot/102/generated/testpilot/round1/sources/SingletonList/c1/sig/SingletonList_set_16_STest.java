package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_set_16_STest {

    @Test
    public void testSet() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("a");

        // Replace the element at index 0 and verify the returned old value
        String oldValue = list.set(0, "b");
        assertEquals("a", oldValue);
        assertEquals("b", list.get(0));

        // Verify that an out‑of‑range index throws IndexOutOfBoundsException
        try {
            list.set(1, "c");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
