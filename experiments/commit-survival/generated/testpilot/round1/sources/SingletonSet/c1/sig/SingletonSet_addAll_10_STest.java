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
 */
public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAll() {
        // Create an empty SingletonSet
        SingletonSet<Integer> set = new SingletonSet<>();

        // 1. Adding a collection that contains a single element should succeed
        List<Integer> oneElement = Arrays.asList(5);
        boolean changed = set.addAll(oneElement);
        assertTrue("addAll should report a change when adding a single element to an empty set", changed);
        assertThat("Set should now contain exactly one element", set.size(), Matchers.is(1));
        assertTrue("Set should contain the added element", set.contains(5));

        // 2. Adding the same element again should report no change and leave the set unchanged
        boolean changedAgain = set.addAll(oneElement);
        assertFalse("addAll should report no change when adding an element already present", changedAgain);
        assertThat("Set size should remain 1 after adding duplicate element", set.size(), Matchers.is(1));

        // 3. Adding a different single element should be rejected (SingletonSet can hold only one element)
        List<Integer> differentElement = Arrays.asList(6);
        try {
            set.addAll(differentElement);
            fail("Adding a different element to a non‑empty SingletonSet should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected behaviour
        }

        // 4. Adding a collection with more than one element should also be rejected
        List<Integer> manyElements = Arrays.asList(7, 8);
        try {
            set.addAll(manyElements);
            fail("Adding a collection with multiple elements should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected behaviour
        }
    }
}
