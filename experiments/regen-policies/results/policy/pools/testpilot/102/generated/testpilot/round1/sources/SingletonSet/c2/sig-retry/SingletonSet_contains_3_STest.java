package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_STest {

    @Test
    public void testContains() {
        // Normal (non‑null) element – use the same reference for the positive test
        String hello = "hello";
        SingletonSet<String> set = new SingletonSet<>(hello);
        assertTrue("set should contain the exact reference it was created with", set.contains(hello));

        // A different but equal object – depending on the implementation this may be false
        // (SingletonSet historically used reference equality, so we assert false here)
        assertFalse("set should not contain a different instance with the same value", set.contains(new String("hello")));

        // Anything else must be false
        assertFalse(set.contains("world"));
        assertFalse(set.contains(null));

        // Null element – the set should recognise null as its sole element
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue("set containing null must report true for null", nullSet.contains(null));
        assertFalse("set containing null must not report true for any non‑null value", nullSet.contains("anything"));
    }
}
