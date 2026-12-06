package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_SBTest {

    @Test
    public void testContains() {
        // A set that holds a single element
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertTrue("The set should contain its sole element", set.contains("hello"));
        assertFalse("The set should not contain a different element", set.contains("world"));
        assertFalse("The set should not contain null", set.contains(null));

        // An empty (un‑initialized) set – should never report containment
        SingletonSet<Object> empty = new SingletonSet<>();
        assertFalse("An empty set should not contain any object", empty.contains("anything"));
        assertFalse("An empty set should not contain null", empty.contains(null));
    }
}
