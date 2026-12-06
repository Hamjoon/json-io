package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;

/**
 * Tests for {@link SingletonList#clear()}.
 */
public class SingletonList_clear_14_STest {

    @Test
    public void testClear() {
        // Arrange: create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Pre‑condition checks
        assertEquals("List should contain exactly one element before clear", 1, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());
        assertTrue("List should contain the inserted element before clear", list.contains("element"));
        Iterator<String> itBefore = list.iterator();
        assertTrue("Iterator should have a next element before clear", itBefore.hasNext());
        assertEquals("Iterator should return the inserted element before clear", "element", itBefore.next());
        assertFalse("Iterator should be exhausted after one element before clear", itBefore.hasNext());

        // Act: clear the list
        list.clear();

        // Assert: list is now empty
        assertTrue("List should be empty after clear", list.isEmpty());
        assertEquals("Size should be zero after clear", 0, list.size());
        assertFalse("List should not contain the previous element after clear", list.contains("element"));
        assertThat("Hamcrest matcher: list should be empty after clear", list, Matchers.empty());

        // Iterator after clear should have no elements
        Iterator<String> itAfter = list.iterator();
        assertFalse("Iterator should have no elements after clear", itAfter.hasNext());
    }
}
