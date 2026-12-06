package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAll() {
        // Case 1: the collection contains the singleton element – no change expected
        SingletonSet<String> set1 = new SingletonSet<>("x");
        boolean changed1 = set1.retainAll(Collections.singleton("x"));
        assertFalse("retainAll should return false when the element is retained", changed1);
        assertEquals("Set should still contain one element", 1, set1.size());
        assertTrue("Set should still contain the original element", set1.contains("x"));

        // Case 2: the collection does NOT contain the singleton element – the set should become empty
        SingletonSet<String> set2 = new SingletonSet<>("y");
        boolean changed2 = set2.retainAll(Collections.emptySet());
        assertTrue("retainAll should return true when the element is removed", changed2);
        assertEquals("Set should be empty after retainAll", 0, set2.size());
        assertFalse("Set should no longer contain the original element", set2.contains("y"));

        // Case 3: passing a null collection should throw NullPointerException
        SingletonSet<String> set3 = new SingletonSet<>("z");
        try {
            set3.retainAll(null);
            fail("retainAll should throw NullPointerException when the collection argument is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
