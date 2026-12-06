package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SingletonList#remove(int)}.
 * The original test expected the element to be removable, but {@code SingletonList}
 * is immutable and throws {@link UnsupportedOperationException} for any removal attempt.
 */
public class SingletonList_remove_18_STest {

    @Test
    public void testRemoveThrowsUnsupportedOperationException() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("hello");

        // Verify initial state
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());

        // Attempt to remove the element at index 0 – should throw UnsupportedOperationException
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from a SingletonList");
        } catch (UnsupportedOperationException e) {
            // Expected exception – verify the message
            assertThat(e.getMessage(), Matchers.containsString("Cannot remove items to SingletonList"));
        }

        // The list should remain unchanged after the failed removal attempt
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());

        // Attempting to remove with a negative index should also throw UnsupportedOperationException
        try {
            list.remove(-1);
            fail("Expected UnsupportedOperationException for negative index removal");
        } catch (UnsupportedOperationException e) {
            // Expected exception – verify the message
            assertThat(e.getMessage(), Matchers.containsString("Cannot remove items to SingletonList"));
        }
    }
}
