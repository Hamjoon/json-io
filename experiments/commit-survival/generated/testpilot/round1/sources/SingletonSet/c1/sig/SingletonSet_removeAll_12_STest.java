package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 */
public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // 1. Element is present in the supplied collection → should be removed and method returns true
        SingletonSet<String> set1 = new SingletonSet<>("a");
        List<String> collContainingA = Arrays.asList("a", "b");
        boolean changed1 = set1.removeAll(collContainingA);
        assertTrue("removeAll should return true when the element is removed", changed1);
        assertTrue("Set should be empty after removal", set1.isEmpty());

        // 2. Element is NOT present in the supplied collection → should stay unchanged and method returns false
        SingletonSet<String> set2 = new SingletonSet<>("c");
        List<String> collWithoutC = Collections.singletonList("x");
        boolean changed2 = set2.removeAll(collWithoutC);
        assertFalse("removeAll should return false when nothing is removed", changed2);
        assertEquals("Set should still contain its single element", 1, set2.size());
        assertTrue("Set should still contain the original element", set2.contains("c"));

        // 3. Passing a null collection should throw NullPointerException
        SingletonSet<String> set3 = new SingletonSet<>("z");
        try {
            set3.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
