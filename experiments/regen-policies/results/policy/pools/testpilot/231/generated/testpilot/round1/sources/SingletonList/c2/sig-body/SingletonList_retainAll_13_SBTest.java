package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#retainAll(java.util.Collection)}.
 */
public class SingletonList_retainAll_13_SBTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("element");

        // Act & Assert: retainAll must throw UnsupportedOperationException.
        try {
            list.retainAll(Collections.singleton("element"));
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message is as expected.
            assertEquals("Cannot remove items from SingletonList", e.getMessage());
        }
    }
}
