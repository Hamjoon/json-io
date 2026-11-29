package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SingletonList#removeAll(java.util.Collection)}.
 */
public class SingletonList_removeAll_12_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange: a SingletonList containing a single element
        SingletonList<String> singleton = new SingletonList<>("element");

        // Act & Assert: removeAll must throw UnsupportedOperationException
        List<String> toRemove = new ArrayList<>(Collections.singletonList("element"));
        try {
            singleton.removeAll(toRemove);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ex) {
            assertEquals("Cannot remove items from SingletonList", ex.getMessage());
        }
    }
}
