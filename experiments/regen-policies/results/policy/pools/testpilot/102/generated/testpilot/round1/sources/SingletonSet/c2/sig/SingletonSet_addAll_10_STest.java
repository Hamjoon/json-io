package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAll() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // 1. Adding a collection with a single element should succeed
        List<String> oneElement = Collections.singletonList("first");
        boolean changed = set.addAll(oneElement);
        assertTrue("addAll should report a change when adding a single element to an empty set", changed);
        assertEquals("Set should contain exactly one element after addAll", 1, set.size());
        assertTrue("Set should contain the added element", set.contains("first"));

        // 2. Adding another collection with a single element when the set already holds an element
        //    should not change the set and should return false
        List<String> anotherOne = Collections.singletonList("second");
        boolean changedAgain = set.addAll(anotherOne);
        assertFalse("addAll should report no change when the set already contains an element", changedAgain);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Original element should still be present", set.contains("first"));
        assertFalse("New element should not have been added", set.contains("second"));

        // 3. Adding a collection with more than one element should throw IllegalArgumentException
        List<String> manyElements = Arrays.asList("a", "b", "c");
        try {
            set.addAll(manyElements);
            fail("addAll should throw IllegalArgumentException when collection size > 1");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
