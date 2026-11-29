package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_STest {

    @Test
    public void testSize() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("test-element");

        // The size of a SingletonSet must always be 1.
        assertEquals("SingletonSet should report size 1", 1, set.size());

        // Verify that size remains 1 after other typical Set operations.
        assertTrue("SingletonSet should contain the inserted element", set.contains("test-element"));
        assertEquals("Size should still be 1 after contains()", 1, set.size());

        // The iterator should also reflect a single element.
        assertTrue("Iterator should have a next element", set.iterator().hasNext());
        assertEquals("Iterator should return the inserted element", "test-element", set.iterator().next());
        assertEquals("Size should still be 1 after iteration", 1, set.size());
    }
}
