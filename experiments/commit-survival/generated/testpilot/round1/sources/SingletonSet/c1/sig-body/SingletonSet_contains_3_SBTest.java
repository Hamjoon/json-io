package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_SBTest {

    @Test
    public void testContains() {
        // A set that holds a single element
        SingletonSet<String> set = new SingletonSet<>("alpha");
        assertTrue("The set should contain its own element", set.contains("alpha"));
        assertFalse("The set should not contain a different element", set.contains("beta"));

        // An empty SingletonSet (its internal element is UNINITIALIZED)
        SingletonSet<Object> emptySet = new SingletonSet<>();
        assertFalse("An empty set should not contain any object", emptySet.contains("anything"));
        assertFalse("An empty set should not contain null", emptySet.contains(null));
    }
}
