package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAll() {
        // 1. Adding from an empty collection should do nothing and return false
        SingletonSet<String> emptySet = new SingletonSet<>();
        boolean addedFromEmpty = emptySet.addAll(Collections.emptyList());
        assertFalse("addAll should return false for an empty collection", addedFromEmpty);
        assertTrue("Set should remain empty after adding from an empty collection", emptySet.isEmpty());

        // 2. Adding a collection that contains exactly one element should succeed
        List<String> oneElement = Collections.singletonList("alpha");
        boolean addedOne = emptySet.addAll(oneElement);
        assertTrue("addAll should return true when a single element is added", addedOne);
        assertEquals("Set should now contain exactly one element", 1, emptySet.size());
        assertTrue("Set should contain the element that was added", emptySet.contains("alpha"));

        // 3. Adding a collection with more than one element must throw IllegalArgumentException
        List<String> manyElements = new ArrayList<>();
        manyElements.add("first");
        manyElements.add("second");
        SingletonSet<String> anotherSet = new SingletonSet<>();
        try {
            anotherSet.addAll(manyElements);
            fail("addAll should throw IllegalArgumentException when the collection size is greater than one");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
        assertTrue("Set should still be empty after a failed addAll", anotherSet.isEmpty());
    }
}
