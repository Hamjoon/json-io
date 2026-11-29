package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 */
public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAll() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // 1. Adding an empty collection should return false and leave the list empty
        boolean resultEmpty = list.addAll(Collections.emptyList());
        assertFalse("addAll on empty collection should return false", resultEmpty);
        assertEquals("List should still be empty", 0, list.size());

        // 2. Adding a collection with a single element should succeed
        List<String> oneItem = Collections.singletonList("first");
        boolean resultOne = list.addAll(oneItem);
        assertTrue("addAll with one element should return true", resultOne);
        assertEquals("List should now contain exactly one element", 1, list.size());
        assertEquals("The stored element should be the one added", "first", list.get(0));

        // 3. Adding another collection (even empty) after the list already holds an element should have no effect
        boolean resultAfterFull = list.addAll(Collections.singletonList("second"));
        assertFalse("addAll when list already contains an element should return false", resultAfterFull);
        assertEquals("List size should remain 1 after failed addAll", 1, list.size());
        assertEquals("Existing element should remain unchanged", "first", list.get(0));

        // 4. Adding an empty collection after the list is full should also return false
        boolean resultEmptyAfterFull = list.addAll(Collections.emptyList());
        assertFalse("addAll with empty collection on a full list should return false", resultEmptyAfterFull);
        assertEquals("List size should still be 1", 1, list.size());
        assertEquals("Existing element should still be unchanged", "first", list.get(0));
    }
}
