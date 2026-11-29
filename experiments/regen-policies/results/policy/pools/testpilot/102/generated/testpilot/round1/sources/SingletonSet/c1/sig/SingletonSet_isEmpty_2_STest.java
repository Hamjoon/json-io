package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SingletonSet#isEmpty()}.
 */
public class SingletonSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonSet always contains exactly one element, so isEmpty() must return false.
        SingletonSet<String> set = new SingletonSet<>("single-element");
        assertThat("SingletonSet should not be empty when it holds an element", set.isEmpty(), is(false));

        // Verify that the size reflects the presence of the single element (sanity check).
        assertEquals("Size of a non‑empty SingletonSet should be 1", 1, set.size());
    }
}
