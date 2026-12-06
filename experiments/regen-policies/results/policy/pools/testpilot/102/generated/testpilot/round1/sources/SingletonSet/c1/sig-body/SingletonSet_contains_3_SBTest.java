package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_SBTest {

    @Test
    public void testContains() {
        // Create a SingletonSet containing a known element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // The set should report true for the element it contains.
        assertTrue(set.contains("hello"));

        // It should report false for any other element.
        assertFalse(set.contains("world"));

        // It should also report false for null when the stored element is non‑null.
        assertFalse(set.contains(null));
    }
}
