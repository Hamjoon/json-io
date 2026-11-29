package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Arrange: create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("first");

        // Act & Assert: invoking add should throw UnsupportedOperationException
        try {
            list.add(0, "second");
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message matches the implementation detail
            assertEquals("Cannot add items to SingletonList", e.getMessage());
        }
    }
}
