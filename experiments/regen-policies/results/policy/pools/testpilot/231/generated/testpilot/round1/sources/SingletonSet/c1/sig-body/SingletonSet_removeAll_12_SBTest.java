package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SingletonSet#removeAll(Collection)}.
 */
public class SingletonSet_removeAll_12_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAll() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("single");

        // Prepare a collection with one or more elements to attempt removal.
        Collection<String> toRemove = Arrays.asList("single", "another");

        // The call must throw UnsupportedOperationException.
        set.removeAll(toRemove);
    }
}
