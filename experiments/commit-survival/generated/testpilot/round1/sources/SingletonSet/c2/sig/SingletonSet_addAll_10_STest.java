package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAll() {
        // 1. Adding to an empty SingletonSet should succeed and store the first element.
        SingletonSet<String> set = new SingletonSet<>();
        List<String> firstBatch = Arrays.asList("first", "second", "third");
        boolean resultFirst = set.addAll(firstBatch);
        assertTrue("addAll should return true when an element is added", resultFirst);
        assertEquals("SingletonSet should contain exactly one element after addAll", 1, set.size());
        assertTrue("The stored element should be the first element of the collection", set.contains("first"));

        // 2. Adding an empty collection should not change the set and return false.
        boolean resultEmpty = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", resultEmpty);
        assertEquals("SingletonSet size should remain unchanged after adding empty collection", 1, set.size());
        assertTrue("Existing element should still be present", set.contains("first"));

        // 3. Adding a collection when the set already holds an element should not replace it.
        List<String> secondBatch = Collections.singletonList("newElement");
        boolean resultSecond = set.addAll(secondBatch);
        assertFalse("addAll should return false when the set already contains an element", resultSecond);
        assertEquals("SingletonSet size should still be one", 1, set.size());
        assertTrue("Original element should remain unchanged", set.contains("first"));
        assertFalse("New element should not have been added", set.contains("newElement"));
    }
}
