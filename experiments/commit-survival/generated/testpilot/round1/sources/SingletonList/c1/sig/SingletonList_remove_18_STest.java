package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Removing the element at index 0 should return the element
        String removed = list.remove(0);
        assertEquals("element", removed);

        // After removal the list should be empty
        assertEquals(0, list.size());

        // Removing again from the now‑empty list should throw IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty SingletonList");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Removing with an out‑of‑range index on a non‑empty list should also throw
        SingletonList<Integer> intList = new SingletonList<>(42);
        try {
            intList.remove(1);
            fail("Expected IndexOutOfBoundsException for index 1 on a SingletonList of size 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
