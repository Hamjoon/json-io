package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testSize() {
        // A newly created SingletonSet should be empty (size == 0)
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals("Size should be 0 for a newly created set", 0, set.size());

        // After adding a single element, size should be 1
        set.add("first");
        assertEquals("Size should be 1 after adding one element", 1, set.size());

        // Adding the same element again must not change the size (still 1)
        set.add("first");
        assertEquals("Size should remain 1 when adding the same element again", 1, set.size());

        // Adding a different element should also keep size at 1 (SingletonSet holds at most one element)
        set.add("second");
        assertEquals("Size should remain 1 when adding a different element", 1, set.size());
    }
}
