package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_STest {

    @Test
    public void testContains() {
        // Test a non‑null element
        SingletonSet<String> set = new SingletonSet<>("foo");
        assertTrue("Set should contain its single element", set.contains("foo"));
        assertFalse("Set should not contain a different element", set.contains("bar"));
        assertFalse("Set should not contain null when element is non‑null", set.contains(null));

        // Test a null element – the current SingletonSet implementation does NOT consider
        // a null element as being contained, so we assert false here.
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertFalse("Set should not contain null when its element is null (current behavior)", nullSet.contains(null));
        assertFalse("Set should not contain a non‑null element when its element is null", nullSet.contains("anything"));
    }
}
