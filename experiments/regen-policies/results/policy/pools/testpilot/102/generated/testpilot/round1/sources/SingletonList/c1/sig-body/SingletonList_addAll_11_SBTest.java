package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonList#addAll(int, java.util.Collection)}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a SingletonList cannot be modified.
 */
public class SingletonList_addAll_11_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> singleton = new SingletonList<>("first");

        // Act: attempt to add a collection of elements at index 0.
        List<String> toAdd = Arrays.asList("second", "third");
        singleton.addAll(0, toAdd);

        // No assert needed – the test will pass only if the expected exception is thrown.
    }
}
