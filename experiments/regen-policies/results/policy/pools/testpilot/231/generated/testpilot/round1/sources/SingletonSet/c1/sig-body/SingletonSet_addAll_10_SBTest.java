package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonSet#addAll(java.util.Collection)}.
 */
public class SingletonSet_addAll_10_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: create a singleton set with a single element
        SingletonSet<String> set = new SingletonSet<>("one");

        // Act: attempt to add a collection of elements
        List<String> toAdd = Arrays.asList("two", "three");
        set.addAll(toAdd);

        // The call above should throw UnsupportedOperationException,
        // so no further assertions are needed.
    }
}
