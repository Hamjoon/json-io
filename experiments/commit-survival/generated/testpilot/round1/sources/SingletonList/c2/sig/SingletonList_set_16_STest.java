package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_set_16_STest {

    @Test
    public void testSet() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("first");

        // Replace the element at index 0 and capture the old value
        String oldValue = list.set(0, "second");

        // Verify that the old value is returned and the new value is stored
        assertEquals("first", oldValue);
        assertEquals("second", list.get(0));

        // Verify that an out‑of‑bounds index throws the correct exception
        try {
            list.set(1, "third");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }

        // Also verify negative index handling
        try {
            list.set(-1, "negative");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
