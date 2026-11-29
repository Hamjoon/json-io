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
        // Arrange: a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> toAdd = Arrays.asList("b", "c");

        // Act: add the collection at the end of the list (index = current size)
        boolean changed = list.addAll(1, toAdd);

        // Assert: the method reports a change
        assertTrue("addAll should return true when elements are added", changed);
        // The list should now contain three elements in the correct order
        assertEquals("List size should be 3 after addAll", 3, list.size());
        assertEquals("First element should remain unchanged", "a", list.get(0));
        assertEquals("Second element should be the first added element", "b", list.get(1));
        assertEquals("Third element should be the second added element", "c", list.get(2));

        // Additional sanity check: adding at the beginning works as expected
        Collection<String> prepend = Arrays.asList("x", "y");
        boolean changedPrepend = list.addAll(0, prepend);
        assertTrue(changedPrepend);
        assertEquals(5, list.size());
        assertEquals("x", list.get(0));
        assertEquals("y", list.get(1));
        assertEquals("a", list.get(2));
        assertEquals("b", list.get(3));
        assertEquals("c", list.get(4));
    }
}
