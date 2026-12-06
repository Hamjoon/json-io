package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemoveThrowsOnNonEmptyList() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("alpha");

        // Verify the list is correctly populated
        assertEquals("list should contain one element", 1, list.size());
        assertEquals("stored element should be 'alpha'", "alpha", list.get(0));

        // Removing an element is not supported – expect UnsupportedOperationException
        try {
            list.remove("alpha");
            fail("Expected UnsupportedOperationException when calling remove on SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // The list should remain unchanged after the failed remove attempt
        assertEquals("list should still contain one element after failed remove", 1, list.size());
        assertEquals("stored element should still be 'alpha'", "alpha", list.get(0));
    }

    @Test
    public void testRemoveThrowsOnEmptyList() {
        // Create a SingletonList that holds a null element
        SingletonList<String> list = new SingletonList<>(null);

        // Verify the list is correctly populated with a null element
        assertEquals("list should contain one element (null)", 1, list.size());
        assertNull("stored element should be null", list.get(0));

        // Removing an element (null) is not supported – expect UnsupportedOperationException
        try {
            list.remove(null);
            fail("Expected UnsupportedOperationException when calling remove on SingletonList with null element");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // The list should remain unchanged after the failed remove attempt
        assertEquals("list should still contain one element after failed remove", 1, list.size());
        assertNull("stored element should still be null", list.get(0));
    }
}
