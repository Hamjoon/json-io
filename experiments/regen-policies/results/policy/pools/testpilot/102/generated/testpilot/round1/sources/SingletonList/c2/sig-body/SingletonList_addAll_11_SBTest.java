package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(int, java.util.Collection)}.
 */
public class SingletonList_addAll_11_SBTest {

    @Test
    public void testAddAllThrowsUnsupportedOperationException() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> singleton = new SingletonList<>("only");

        // Act & Assert: invoking addAll must throw UnsupportedOperationException.
        try {
            List<String> toAdd = Collections.singletonList("extra");
            singleton.addAll(0, toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ex) {
            // Expected path – optionally verify the message.
            assertEquals("Cannot add items to SingletonList", ex.getMessage());
        }
    }
}
