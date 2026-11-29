package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testSize() {
        // An empty SingletonSet should report size 0
        SingletonSet<Object> empty = new SingletonSet<>();
        assertEquals("Empty SingletonSet should have size 0", 0, empty.size());

        // After adding a single element the size must be 1
        SingletonSet<Object> set = new SingletonSet<>();
        boolean added = set.add("element");
        assertTrue("Element should be added successfully", added);
        assertEquals("SingletonSet with one element should have size 1", 1, set.size());
    }
}
