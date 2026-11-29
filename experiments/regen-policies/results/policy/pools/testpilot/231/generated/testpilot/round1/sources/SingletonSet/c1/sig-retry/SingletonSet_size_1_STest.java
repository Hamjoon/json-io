package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_STest {

    @Test
    public void testSize() {
        // Create a SingletonSet with a non‑null element and verify size is 1
        SingletonSet<String> set = new SingletonSet<>("element");
        assertEquals("SingletonSet should contain exactly one element", 1, set.size());

        // Create a SingletonSet with a null element and verify size is 0 (null is treated as empty)
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertEquals("SingletonSet should be empty when constructed with null", 0, nullSet.size());
    }
}
