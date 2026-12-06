package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SingletonSet#retainAll(java.util.Collection)}.
 * The current implementation of {@code SingletonSet} is immutable and
 * therefore throws {@link UnsupportedOperationException} for any
 * mutating operation, including {@code retainAll}. These tests verify
 * that the expected exception is thrown.
 */
public class SingletonSet_retainAll_11_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllWhenCollectionContainsElement() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("foo");

        // Collection that contains the element.
        List<String> containing = new ArrayList<>();
        containing.add("foo");

        // This call must throw UnsupportedOperationException.
        set.retainAll(containing);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllWhenCollectionDoesNotContainElement() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("foo");

        // Collection that does NOT contain the element.
        List<String> notContaining = Collections.emptyList();

        // This call must throw UnsupportedOperationException.
        set.retainAll(notContaining);
    }
}
