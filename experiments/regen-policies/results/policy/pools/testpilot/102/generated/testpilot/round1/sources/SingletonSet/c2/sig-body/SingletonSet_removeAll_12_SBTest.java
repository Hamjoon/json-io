package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

public class SingletonSet_removeAll_12_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a singleton set containing a single element
        SingletonSet<String> set = new SingletonSet<>("element");

        // Act & Assert: removeAll must throw UnsupportedOperationException with the expected message
        try {
            set.removeAll(Collections.singletonList("element"));
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot remove items from singleton set", e.getMessage());
        }
    }
}
