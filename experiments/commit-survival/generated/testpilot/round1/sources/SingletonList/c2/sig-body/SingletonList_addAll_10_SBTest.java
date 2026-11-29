package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Arrays;

/**
 * Tests for {@link SingletonList#addAll(Collection)} which is expected to
 * always throw {@link UnsupportedOperationException}.
 */
public class SingletonList_addAll_10_SBTest {

    @Test
    public void testAddAll() {
        // Arrange: a SingletonList containing a single element
        SingletonList<String> singleton = new SingletonList<>("only");

        // A collection to attempt to add
        Collection<String> toAdd = Arrays.asList("first", "second");

        // Act & Assert: addAll must throw UnsupportedOperationException with the correct message
        try {
            singleton.addAll(toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add items to SingletonList", e.getMessage());
        }
    }
}
