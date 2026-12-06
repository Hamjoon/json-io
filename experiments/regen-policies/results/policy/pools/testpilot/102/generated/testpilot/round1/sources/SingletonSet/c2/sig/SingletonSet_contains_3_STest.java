package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_STest {

    @Test
    public void testContains() {
        // Normal element
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertTrue(set.contains("hello"));
        assertFalse(set.contains("world"));
        assertFalse(set.contains(null));

        // Null element
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue(nullSet.contains(null));
        assertFalse(nullSet.contains("anything"));
    }
}
