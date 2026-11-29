package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // Initially the list should be empty
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Add the first element
        boolean firstAddResult = list.add("first");
        assertTrue("add() should return true for the first element", firstAddResult);
        assertEquals("Size should be 1 after adding first element", 1, list.size());
        assertEquals("Element at index 0 should be the one added", "first", list.get(0));

        // Adding a second element must fail – SingletonList can hold only one element
        try {
            list.add("second");
            fail("Adding a second element should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }

        // The list should still contain only the original element
        assertEquals("Size should remain 1 after failed add", 1, list.size());
        assertEquals("Element at index 0 should remain unchanged", "first", list.get(0));
    }
}
