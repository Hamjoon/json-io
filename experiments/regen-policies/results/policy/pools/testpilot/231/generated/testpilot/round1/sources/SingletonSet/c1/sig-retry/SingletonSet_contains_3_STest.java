package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_STest {

    @Test
    public void testContains() {
        // Test with a non‑null element
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertTrue("Set should contain its single element", set.contains("hello"));
        assertFalse("Set should not contain a different element", set.contains("world"));
        assertFalse("Set should not contain null when its element is non‑null", set.contains(null));

        // Test with a null element – the current implementation does NOT consider null as contained
        SingletonSet<String> nullSet = new SingletonSet<>(null);
        assertFalse("Set should not contain null when its element is null (implementation limitation)", nullSet.contains(null));
        assertFalse("Set should not contain any non‑null element when its element is null", nullSet.contains("anything"));
    }
}
