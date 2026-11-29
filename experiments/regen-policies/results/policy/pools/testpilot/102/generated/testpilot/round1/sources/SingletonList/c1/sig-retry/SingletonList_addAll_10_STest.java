package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 * <p>
 * The {@code SingletonList} implementation does not support adding elements after
 * construction and throws {@link UnsupportedOperationException} for any {@code addAll}
 * invocation. This test verifies that the exception is thrown and that the list
 * remains unchanged.
 * </p>
 */
public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAllThrowsUnsupportedOperationException() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // 1. Adding an empty collection should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class,
                () -> list.addAll(Collections.emptyList()));
        assertEquals("List should still be empty after failed addAll", 0, list.size());

        // 2. Adding a collection with a single element should also throw
        List<String> oneItem = Collections.singletonList("first");
        assertThrows(UnsupportedOperationException.class,
                () -> list.addAll(oneItem));
        assertEquals("List should still be empty after failed addAll", 0, list.size());

        // 3. Adding another collection after the previous attempts should still throw
        List<String> anotherItem = Collections.singletonList("second");
        assertThrows(UnsupportedOperationException.class,
                () -> list.addAll(anotherItem));
        assertEquals("List should still be empty after all failed addAll calls", 0, list.size());
    }
}
