package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 *
 * The current implementation of {@code SingletonList} is immutable and does not support
 * adding elements after construction. Therefore every call to {@code addAll} must throw
 * {@link UnsupportedOperationException}, regardless of the collection being added or
 * the current state of the list.
 */
public class SingletonList_addAll_10_STest {

    /**
     * Adding a non‑empty collection to an empty {@code SingletonList}
     * must throw {@code UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWithElementsThrows() {
        SingletonList<String> list = new SingletonList<>();
        List<String> toAdd = Collections.singletonList("first");
        // This call is expected to throw UnsupportedOperationException
        list.addAll(toAdd);
    }

    /**
     * Adding an empty collection to an empty {@code SingletonList}
     * must also throw {@code UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWithEmptyCollectionThrows() {
        SingletonList<String> list = new SingletonList<>();
        // This call is expected to throw UnsupportedOperationException
        list.addAll(Collections.emptyList());
    }

    /**
     * Adding any collection to a {@code SingletonList} that already contains an element
     * must throw {@code UnsupportedOperationException}.  The {@code SingletonList}
     * provides a constructor that accepts a single element, which we use to create a
     * pre‑populated instance.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllToNonEmptyListThrows() {
        // Create a SingletonList that already holds an element.
        SingletonList<String> list = new SingletonList<>("alreadyPresent");
        // Attempt to add another collection – should fail.
        list.addAll(Collections.singletonList("newElement"));
    }
}
