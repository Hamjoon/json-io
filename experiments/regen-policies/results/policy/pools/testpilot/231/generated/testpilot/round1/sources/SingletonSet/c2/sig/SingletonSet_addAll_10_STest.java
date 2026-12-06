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
        List<String> single = Collections.singletonList("first");
        boolean addedSingle = set.addAll(single);
        assertTrue("addAll should return true when adding a single element to an empty set", addedSingle);
        assertEquals("Set should contain exactly one element after successful addAll", 1, set.size());
        assertTrue("Set should contain the element that was added", set.contains("first"));

        // 2. Adding another collection with a different single element should fail (set already has an element)
        List<String> anotherSingle = Collections.singletonList("second");
        boolean addedAnother = set.addAll(anotherSingle);
        assertFalse("addAll should return false when the set already contains an element", addedAnother);
        assertEquals("Set size must remain unchanged after failed addAll", 1, set.size());
        assertTrue("Original element must remain unchanged after failed addAll", set.contains("first"));
        assertFalse("Set must not contain the new element after failed addAll", set.contains("second"));

        // 3. Adding a collection with multiple elements should also fail
        List<String> multiple = Arrays.asList("third", "fourth");
        boolean addedMultiple = set.addAll(multiple);
        assertFalse("addAll should return false when collection size > 1", addedMultiple);
        assertEquals("Set size must remain unchanged after attempting to add multiple elements", 1, set.size());
        assertTrue("Set must still contain the original element after attempting to add multiple elements", set.contains("first"));
    }
}
