package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 */
public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAll() {
        // 1. Adding an empty collection should return false and leave the list empty.
        SingletonList<String> emptyList = new SingletonList<>();
        List<String> emptyColl = Collections.emptyList();
        assertFalse("addAll on empty collection should return false", emptyList.addAll(emptyColl));
        assertEquals("List should remain empty", 0, emptyList.size());

        // 2. Adding a single‑element collection to an empty list should succeed.
        List<String> oneElem = Collections.singletonList("first");
        assertTrue("addAll on single‑element collection should return true", emptyList.addAll(oneElem));
        assertEquals("List should now contain one element", 1, emptyList.size());
        assertEquals("Element should be the one added", "first", emptyList.get(0));

        // 3. Adding another collection when the list already holds an element should throw IllegalStateException.
        List<String> anotherOne = Collections.singletonList("second");
        try {
            emptyList.addAll(anotherOne);
            fail("Expected IllegalStateException when adding to a non‑empty SingletonList");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // 4. Adding a collection with more than one element to an empty list should throw IllegalArgumentException.
        SingletonList<String> multiList = new SingletonList<>();
        List<String> manyElems = Arrays.asList("a", "b");
        try {
            multiList.addAll(manyElems);
            fail("Expected IllegalArgumentException when adding a collection larger than one element");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
