package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 */
public class SingletonSet_removeAll_12_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAll() {
        // Arrange: create a singleton set with a single element
        SingletonSet<String> set = new SingletonSet<>("element");

        // Act: attempt to remove a collection of elements
        List<String> toRemove = Arrays.asList("element", "another");
        set.removeAll(toRemove);

        // The method is expected to throw UnsupportedOperationException,
        // so no further assertions are required.
    }
}
