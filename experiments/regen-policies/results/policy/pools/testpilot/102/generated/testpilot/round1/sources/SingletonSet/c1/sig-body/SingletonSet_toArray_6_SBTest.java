package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class SingletonSet_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // 1. Empty SingletonSet should return the supplied array unchanged
        SingletonSet<String> emptySet = new SingletonSet<>();
        String[] supplied = new String[1];
        String[] resultEmpty = emptySet.toArray(supplied);
        // The same instance should be returned and its contents unchanged (still null)
        assertSame("Empty set should return the original array instance", supplied, resultEmpty);
        assertNull("First element should remain null for empty set", resultEmpty[0]);

        // 2. SingletonSet with an element, array length > 0
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("Adding element must succeed", set.add("hello"));
        String[] target = new String[2]; // longer than needed
        String[] result = set.toArray(target);
        // Should return the same array instance
        assertSame("Array with sufficient length should be returned unchanged", target, result);
        // First slot must contain the element, second slot must be null per contract
        assertEquals("First element must be the stored value", "hello", result[0]);
        assertNull("Second element must be null when array is larger than needed", result[1]);

        // 3. SingletonSet with an element, array length == 0
        String[] zeroLength = new String[0];
        String[] created = set.toArray(zeroLength);
        // Should be a new array of length 1
        assertNotSame("Zero‑length array should cause creation of a new array", zeroLength, created);
        assertEquals("Created array must have length 1", 1, created.length);
        assertEquals("Created array must contain the stored element", "hello", created[0]);
    }
}
