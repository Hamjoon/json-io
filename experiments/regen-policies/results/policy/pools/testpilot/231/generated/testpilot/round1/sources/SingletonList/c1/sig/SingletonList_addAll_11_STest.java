package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SingletonList#addAll(int, Collection)}.
 */
public class SingletonList_addAll_11_STest {

    @Test
    public void testAddAll() {
        // Arrange: a singleton list containing a single element.
        SingletonList<String> list = new SingletonList<>("original");

        // Act & Assert: addAll must throw UnsupportedOperationException because the list is immutable.
        Collection<String> toAdd = Arrays.asList("first", "second");
        try {
            list.addAll(0, toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the original list is unchanged.
        assertEquals("List size should remain 1 after failed addAll", 1, list.size());
        assertEquals("Original element must stay unchanged", "original", list.get(0));
    }
}
