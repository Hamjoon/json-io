package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_addAll_11_SBTest {

    @Test
    public void testAddAll() {
        // Arrange: a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("single");

        // Act & Assert: addAll must throw UnsupportedOperationException with the expected message
        try {
            list.addAll(0, java.util.Arrays.asList("a", "b"));
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add items to SingletonList", e.getMessage());
        }
    }
}
