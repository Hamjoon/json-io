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

        // Create a SingletonSet with a null element and verify size is still 1
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertEquals("SingletonSet should contain exactly one element even if it is null", 1, nullSet.size());
    }
}
