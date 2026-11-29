package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_removeAll_12_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");
        // Prepare a collection that contains the same element
        Collection<String> toRemove = Collections.singleton("element");

        try {
            // Act: attempt to remove elements
            list.removeAll(toRemove);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ex) {
            // Assert: verify the exception message
            assertEquals("Cannot remove items from SingletonList", ex.getMessage());
        }
    }
}
