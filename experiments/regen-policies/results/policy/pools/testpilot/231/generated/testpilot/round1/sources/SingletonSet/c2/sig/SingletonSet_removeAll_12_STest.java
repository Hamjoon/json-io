package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 */
public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // Case 1: collection contains the singleton element – should be removed and return true
        SingletonSet<String> set1 = new SingletonSet<>("alpha");
        List<String> containsAlpha = new ArrayList<>();
        containsAlpha.add("alpha");
        boolean changed1 = set1.removeAll(containsAlpha);
        assertTrue("removeAll should return true when the element is present", changed1);
        assertTrue("Set should be empty after removal", set1.isEmpty());
        assertEquals("Size should be 0 after removal", 0, set1.size());

        // Case 2: collection does NOT contain the singleton element – should stay unchanged and return false
        SingletonSet<Integer> set2 = new SingletonSet<>(42);
        List<Integer> doesNotContain = Collections.singletonList(99);
        boolean changed2 = set2.removeAll(doesNotContain);
        assertFalse("removeAll should return false when the element is absent", changed2);
        assertFalse("Set should not be empty when removal did not occur", set2.isEmpty());
        assertEquals("Size should remain 1 when removal did not occur", 1, set2.size());
        assertTrue("Set should still contain the original element", set2.contains(42));
    }
}
