package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 * <p>
 * The {@code SingletonSet} implementation does not support removal operations.
 * All calls to {@code removeAll} must therefore throw {@link UnsupportedOperationException}.
 */
public class SingletonSet_removeAll_12_STest {

    @Test
    public void removeAllWhenCollectionContainsElementThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        List<String> collContainingA = Arrays.asList("a", "b");

        try {
            set.removeAll(collContainingA);
            fail("removeAll should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected – removal is not supported
        }

        // the set must remain unchanged
        assertFalse("Set should still be non‑empty", set.isEmpty());
        assertEquals("Set should still contain exactly one element", 1, set.size());
        assertTrue("Set should still contain the original element", set.contains("a"));
    }

    @Test
    public void removeAllWhenCollectionDoesNotContainElementThrows() {
        SingletonSet<String> set = new SingletonSet<>("c");
        List<String> collWithoutC = Collections.singletonList("x");

        try {
            set.removeAll(collWithoutC);
            fail("removeAll should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected – removal is not supported
        }

        // the set must remain unchanged
        assertEquals("Set should still contain exactly one element", 1, set.size());
        assertTrue("Set should still contain the original element", set.contains("c"));
    }

    @Test
    public void removeAllWithNullCollectionThrows() {
        SingletonSet<String> set = new SingletonSet<>("z");

        try {
            set.removeAll(null);
            fail("removeAll(null) should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected – removal is not supported (null check is not reached)
        }
    }
}
