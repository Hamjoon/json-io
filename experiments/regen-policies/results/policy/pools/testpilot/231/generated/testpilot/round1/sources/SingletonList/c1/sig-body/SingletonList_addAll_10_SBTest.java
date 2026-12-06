package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Arrays;

public class SingletonList_addAll_10_SBTest {

    @Test
    public void testAddAll() {
        // Arrange: a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("first");

        // Act & Assert: addAll must throw UnsupportedOperationException with the expected message
        Collection<String> toAdd = Arrays.asList("second", "third");
        try {
            list.addAll(toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add items to SingletonList", e.getMessage());
        }
    }
}
