package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty SingletonSet and verify its size is 0
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals("Empty SingletonSet should have size 0", 0, set.size());

        // Add a single element and verify the size becomes 1
        set.add("element");
        assertEquals("SingletonSet with one element should have size 1", 1, set.size());
    }
}
