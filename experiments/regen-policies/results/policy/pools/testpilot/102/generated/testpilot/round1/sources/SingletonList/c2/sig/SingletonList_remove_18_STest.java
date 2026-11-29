package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemove() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("hello");

        // Verify initial state
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());

        // Remove the element at index 0
        String removed = list.remove(0);
        assertEquals("hello", removed);

        // After removal the list should be empty
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());

        // Attempting to remove again should throw IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty SingletonList");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception
            assertThat(e.getMessage(), Matchers.containsString("Index: 0"));
        }

        // Removing with a negative index should also throw IndexOutOfBoundsException
        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception
            assertThat(e.getMessage(), Matchers.containsString("Index: -1"));
        }
    }
}
