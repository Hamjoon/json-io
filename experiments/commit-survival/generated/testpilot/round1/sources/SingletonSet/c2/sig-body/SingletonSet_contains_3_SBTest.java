package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_SBTest {

    @Test
    public void testContains() {
        // Empty SingletonSet – should contain nothing
        SingletonSet<String> emptySet = new SingletonSet<>();
        assertFalse("Empty set should not contain any element", emptySet.contains("anything"));
        assertFalse("Empty set should not contain null", emptySet.contains(null));

        // SingletonSet with a single element
        String element = "uniqueElement";
        SingletonSet<String> singleton = new SingletonSet<>(element);
        assertTrue("Set should contain its sole element", singleton.contains(element));
        assertFalse("Set should not contain a different element", singleton.contains("different"));
        assertFalse("Set should not contain null when element is non‑null", singleton.contains(null));
    }
}
