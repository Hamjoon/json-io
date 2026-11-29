package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_STest {

    @Test
    public void testAdd() {
        // Insert at the beginning of a singleton list
        SingletonList<String> list = new SingletonList<>("first");
        list.add(0, "zero");
        assertEquals("Size should be 2 after insertion at index 0", 2, list.size());
        assertEquals("Element at index 0 should be the newly added value", "zero", list.get(0));
        assertEquals("Element at index 1 should be the original value", "first", list.get(1));

        // Append to the end of a singleton list
        SingletonList<String> list2 = new SingletonList<>("first");
        list2.add(1, "second");
        assertEquals("Size should be 2 after appending at index 1", 2, list2.size());
        assertEquals("Element at index 0 should remain the original value", "first", list2.get(0));
        assertEquals("Element at index 1 should be the newly added value", "second", list2.get(1));

        // Adding at an invalid index should throw IndexOutOfBoundsException
        SingletonList<String> list3 = new SingletonList<>("first");
        try {
            list3.add(2, "invalid");
            fail("Adding at index 2 should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception
        }
    }
}
