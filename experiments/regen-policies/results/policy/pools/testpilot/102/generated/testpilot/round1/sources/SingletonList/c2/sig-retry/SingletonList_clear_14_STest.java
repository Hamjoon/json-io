package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;

/**
 * Tests for {@link SingletonList#clear()}.
 * <p>
 * {@link SingletonList} is immutable – calling {@code clear()} is expected to throw
 * {@link UnsupportedOperationException}. This test verifies that the exception is thrown
 * and that the list remains unchanged after the attempted clear operation.
 * </p>
 */
public class SingletonList_clear_14_STest {

    @Test
    public void testClearThrowsUnsupportedOperationException() {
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

        // Act & Assert: clear() must throw UnsupportedOperationException
        try {
            list.clear();
            fail("Expected UnsupportedOperationException when calling clear() on SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception – nothing to do
        }

        // Verify that the list is still unchanged after the failed clear attempt
        assertFalse("List should still not be empty after failed clear", list.isEmpty());
        assertEquals("Size should remain one after failed clear", 1, list.size());
        assertTrue("List should still contain the original element after failed clear", list.contains("element"));
        assertThat("Hamcrest matcher: list should still contain exactly one element", list, Matchers.hasSize(1));

        // Iterator after the failed clear should still return the element
        Iterator<String> itAfter = list.iterator();
        assertTrue("Iterator should have a next element after failed clear", itAfter.hasNext());
        assertEquals("Iterator should still return the original element after failed clear", "element", itAfter.next());
        assertFalse("Iterator should be exhausted after one element after failed clear", itAfter.hasNext());
    }
}
