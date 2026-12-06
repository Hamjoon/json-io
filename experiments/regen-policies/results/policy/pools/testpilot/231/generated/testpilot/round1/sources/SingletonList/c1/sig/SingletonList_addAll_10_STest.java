package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 */
public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAll() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("first");

        // Verify initial state
        assertEquals("Initial size should be 1", 1, list.size());
        assertEquals("Initial element should be 'first'", "first", list.get(0));

        // Add a non‑empty collection
        List<String> toAdd = Arrays.asList("second", "third");
        boolean changed = list.addAll(toAdd);

        // The method should report that the list was modified
        assertTrue("addAll should return true when elements are added", changed);
        // The list should now contain all three elements in order
        assertEquals("Size after addAll should be 3", 3, list.size());
        assertEquals("Element 0 should still be 'first'", "first", list.get(0));
        assertEquals("Element 1 should be 'second'", "second", list.get(1));
        assertEquals("Element 2 should be 'third'", "third", list.get(2));

        // Add an empty collection – list should remain unchanged
        List<String> empty = Collections.emptyList();
        boolean unchanged = list.addAll(empty);

        // The method should report no modification
        assertFalse("addAll should return false when the collection is empty", unchanged);
        // Size and contents must stay the same
        assertEquals("Size should remain 3 after adding empty collection", 3, list.size());
        assertThat(list, Matchers.contains("first", "second", "third"));
    }
}
