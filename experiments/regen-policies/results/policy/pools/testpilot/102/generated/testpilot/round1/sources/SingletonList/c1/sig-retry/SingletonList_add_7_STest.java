package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_STest {

    /**
     * Verify that attempting to add an element to a {@link SingletonList}
     * throws an {@link UnsupportedOperationException}. The original
     * implementation of {@code SingletonList.add} is deliberately immutable
     * and signals this by throwing the exception, so the test must expect it
     * rather than checking a boolean return value.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddThrowsUnsupportedOperationException() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // Attempt to add an element – this should throw UnsupportedOperationException
        list.add("first");
    }

    /**
     * Additional sanity check: after the exception the list should still be empty.
     * The exception is caught so we can continue with assertions.
     */
    @Test
    public void testListRemainsEmptyAfterFailedAdd() {
        SingletonList<String> list = new SingletonList<>();

        try {
            list.add("first");
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The list should still be empty
        assertEquals("List size should be 0 after failed add", 0, list.size());
        // Accessing any index should also throw an exception (IndexOutOfBounds)
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing element of empty list");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
