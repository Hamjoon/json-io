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
        SingletonList<String> list = new SingletonList<>("first");

        // Act & Assert: addAll on a SingletonList must throw UnsupportedOperationException.
        Collection<String> toAdd = Arrays.asList("second", "third");
        try {
            list.addAll(0, toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }

        // Verify that the original list is unchanged.
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }
}
