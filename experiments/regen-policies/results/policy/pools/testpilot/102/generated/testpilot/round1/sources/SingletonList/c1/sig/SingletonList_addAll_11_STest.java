package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests the {@code addAll(int, Collection<? extends T>)} method of {@link SingletonList}.
 * The {@code SingletonList} is immutable; therefore any attempt to add elements should
 * result in an {@link UnsupportedOperationException}.
 */
public class SingletonList_addAll_11_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("only");

        // Act: attempt to add a collection at index 0.
        Collection<String> toAdd = Arrays.asList("first", "second");
        list.addAll(0, toAdd);

        // The test will pass only if an UnsupportedOperationException is thrown.
        // No further assertions are required.
    }
}
