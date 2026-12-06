package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SingletonList#addAll(int, Collection)}.
 *
 * The {@code SingletonList} implementation is immutable – any attempt to
 * modify it (including {@code addAll}) must result in an
 * {@link UnsupportedOperationException}.  The original test expected the
 * list to be mutable, which caused the failure.  This test now verifies the
 * correct immutable behaviour.
 */
public class SingletonList_addAll_11_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtEndThrows() {
        // Arrange: a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> toAdd = Arrays.asList("b", "c");

        // Act: attempt to add the collection at the end of the list (index = current size)
        // This must throw UnsupportedOperationException
        list.addAll(1, toAdd);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtBeginningThrows() {
        // Arrange: a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> prepend = Arrays.asList("x", "y");

        // Act: attempt to add the collection at the beginning of the list (index = 0)
        // This must throw UnsupportedOperationException
        list.addAll(0, prepend);
    }

    @Test
    public void testListRemainsUnchangedAfterFailedAddAll() {
        // Arrange
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> toAdd = Arrays.asList("b", "c");

        // Act & Verify: calling addAll should throw, and the list should stay unchanged
        try {
            list.addAll(1, toAdd);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Assert: the original list still contains only the original element
        assertEquals("List size should remain 1", 1, list.size());
        assertEquals("Only element should remain unchanged", "a", list.get(0));
    }
}
