package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAll() {
        // Case 1: collection contains the singleton element – no change expected
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> containsAlpha = Arrays.asList("alpha", "beta", "gamma");
        boolean changed = set.retainAll(containsAlpha);
        assertFalse("retainAll should return false when the element is retained", changed);
        assertTrue("Set should still contain the original element", set.contains("alpha"));
        assertEquals("Set size should remain 1", 1, set.size());

        // Case 2: collection does NOT contain the singleton element – set should become empty
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        Collection<Integer> doesNotContain = Collections.singletonList(99);
        boolean changed2 = intSet.retainAll(doesNotContain);
        assertTrue("retainAll should return true when the element is removed", changed2);
        assertFalse("Set should no longer contain the original element", intSet.contains(42));
        assertEquals("Set size should be 0 after removal", 0, intSet.size());

        // Case 3: null collection should throw NullPointerException
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when passing null to retainAll");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
