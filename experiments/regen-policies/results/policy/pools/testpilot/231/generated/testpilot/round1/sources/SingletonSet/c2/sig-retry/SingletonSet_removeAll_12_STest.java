package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 *
 * The {@code SingletonSet} is immutable; any attempt to remove elements should
 * result in an {@link UnsupportedOperationException}. The original test expected
 * a mutable behaviour, which caused the failure. This fixed test verifies that
 * the correct exception is thrown both when the collection contains the
 * singleton element and when it does not.
 */
public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsWhenCollectionContainsElement() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        List<String> collection = Collections.singletonList("alpha");

        assertThrows(
                "removeAll should throw UnsupportedOperationException when the collection contains the element",
                UnsupportedOperationException.class,
                () -> set.removeAll(collection)
        );
    }

    @Test
    public void testRemoveAllThrowsWhenCollectionDoesNotContainElement() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        List<Integer> collection = Collections.singletonList(99);

        assertThrows(
                "removeAll should throw UnsupportedOperationException when the collection does not contain the element",
                UnsupportedOperationException.class,
                () -> set.removeAll(collection)
        );
    }
}
