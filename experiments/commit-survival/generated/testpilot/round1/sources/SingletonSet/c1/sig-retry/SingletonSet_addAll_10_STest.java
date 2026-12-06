package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonSet#addAll(java.util.Collection)}.
 * <p>
 * {@link SingletonSet} is immutable – any attempt to modify it (including {@code addAll})
 * results in an {@link UnsupportedOperationException}. This test verifies that behaviour
 * and also confirms that the set remains unchanged after such attempts.
 */
public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAllUnsupportedOperation() {
        // Create a SingletonSet that already contains an element
        SingletonSet<Integer> set = new SingletonSet<>(5);

        // Verify the initial state
        assertThat("Initial set size should be 1", set.size(), Matchers.is(1));
        assertTrue("Set should contain the initial element", set.contains(5));

        // 1. Adding a collection that contains the same element
        List<Integer> sameElement = Arrays.asList(5);
        try {
            set.addAll(sameElement);
            fail("addAll should throw UnsupportedOperationException when called on a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }

        // 2. Adding a collection that contains a different element
        List<Integer> differentElement = Arrays.asList(6);
        try {
            set.addAll(differentElement);
            fail("addAll should throw UnsupportedOperationException when called on a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }

        // 3. Adding a collection with more than one element
        List<Integer> manyElements = Arrays.asList(7, 8);
        try {
            set.addAll(manyElements);
            fail("addAll should throw UnsupportedOperationException when called on a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }

        // Verify that the set is still unchanged after the failed attempts
        assertThat("Set size should remain 1 after failed addAll calls", set.size(), Matchers.is(1));
        assertTrue("Set should still contain the original element", set.contains(5));
    }
}
