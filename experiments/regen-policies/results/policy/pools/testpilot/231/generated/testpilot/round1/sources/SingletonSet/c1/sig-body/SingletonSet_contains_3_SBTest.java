package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_SBTest {

    @Test
    public void testContains() {
        // A SingletonSet that holds a concrete element
        SingletonSet<String> set = new SingletonSet<>("hello");
        // The element that was supplied should be reported as contained
        assertTrue("Set should contain the element it was constructed with", set.contains("hello"));
        // Any other value must not be reported as contained
        assertFalse("Set should not contain a different element", set.contains("world"));
        // Null is also not contained (the stored element is non‑null)
        assertFalse("Set should not contain null when element is non‑null", set.contains(null));

        // A SingletonSet created with the no‑arg constructor is uninitialized
        SingletonSet<String> empty = new SingletonSet<>();
        // No element has been set, so contains must always return false
        assertFalse("Empty set should not contain any element", empty.contains("anything"));
        assertFalse("Empty set should not contain null", empty.contains(null));
    }
}
