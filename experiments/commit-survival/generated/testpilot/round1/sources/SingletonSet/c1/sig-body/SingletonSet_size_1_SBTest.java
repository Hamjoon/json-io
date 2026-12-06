package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty SingletonSet and verify its size is 0
        SingletonSet<Object> emptySet = new SingletonSet<>();
        assertEquals("Empty SingletonSet should have size 0", 0, emptySet.size());

        // Add a single element and verify the size becomes 1
        emptySet.add("firstElement");
        assertEquals("SingletonSet with one element should have size 1", 1, emptySet.size());

        // Adding a second (different) element should not change the size (still 1)
        emptySet.add("secondElement");
        assertEquals("SingletonSet should still have size 1 after attempting to add a second element", 1, emptySet.size());
    }
}
