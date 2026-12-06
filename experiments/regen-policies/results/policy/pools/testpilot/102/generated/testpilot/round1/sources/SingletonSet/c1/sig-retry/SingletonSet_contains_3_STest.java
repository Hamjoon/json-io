package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_STest {

    @Test
    public void testContains() {
        // Normal non‑null element
        String element = "testValue";
        SingletonSet<String> set = new SingletonSet<>(element);
        assertTrue("Set should contain its own element", set.contains(element));
        assertFalse("Set should not contain a different element", set.contains("different"));
        assertFalse("Set should not contain null when element is non‑null", set.contains(null));

        // Null element case – SingletonSet does not treat null as a valid contained value
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertFalse("Set should not contain null when its element is null", nullSet.contains(null));
        assertFalse("Set should not contain any non‑null element when its element is null", nullSet.contains("anything"));
    }
}
