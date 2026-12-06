package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_set_16_STest {

    @Test
    public void testSet() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("first");

        // Replace the element at index 0 and verify the returned old value
        String old = list.set(0, "second");
        assertEquals("first", old);
        assertEquals("second", list.get(0));

        // Verify that setting at an out‑of‑range positive index throws IndexOutOfBoundsException
        try {
            list.set(1, "third");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Verify that setting at a negative index also throws IndexOutOfBoundsException
        try {
            list.set(-1, "third");
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
