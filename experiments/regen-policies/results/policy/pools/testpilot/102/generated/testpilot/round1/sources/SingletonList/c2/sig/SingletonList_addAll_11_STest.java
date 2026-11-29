package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.Collection;
import java.util.Arrays;

/**
 * Tests the {@code addAll(int, Collection<? extends T>)} method of {@link SingletonList}.
 * The {@code SingletonList} is immutable, therefore any attempt to add elements must
 * result in an {@link UnsupportedOperationException}.
 */
public class SingletonList_addAll_11_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: a singleton list containing a single element.
        SingletonList<String> list = new SingletonList<>("only");

        // Act: try to add a collection of elements at index 0.
        Collection<String> toAdd = Arrays.asList("first", "second");
        list.addAll(0, toAdd);

        // No assertions needed – the test passes only if the expected exception is thrown.
    }
}
