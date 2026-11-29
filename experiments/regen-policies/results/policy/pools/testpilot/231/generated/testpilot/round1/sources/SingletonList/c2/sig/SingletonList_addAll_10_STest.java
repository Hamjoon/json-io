package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAll() {
        // 1. Adding a single element to an empty SingletonList should succeed
        SingletonList<String> list = new SingletonList<>();
        Collection<String> one = Collections.singletonList("first");
        boolean added = list.addAll(one);
        assertTrue("addAll should return true when a single element is added", added);
        assertEquals("List size should be 1 after adding one element", 1, list.size());
        assertEquals("The element stored should be the one added", "first", list.get(0));

        // 2. Adding an empty collection should return false and leave the list unchanged
        boolean addedEmpty = list.addAll(Collections.emptyList());
        assertFalse("addAll should return false when adding an empty collection", addedEmpty);
        assertEquals("List size should remain 1 after attempting to add empty collection", 1, list.size());

        // 3. Adding a collection with more than one element to an empty list should fail
        SingletonList<String> list2 = new SingletonList<>();
        Collection<String> many = Arrays.asList("a", "b");
        try {
            list2.addAll(many);
            fail("addAll should throw IllegalStateException when adding more than one element to a SingletonList");
        } catch (IllegalStateException e) {
            // expected
        }

        // 4. Adding any collection to a non‑empty SingletonList should also throw IllegalStateException
        try {
            list.addAll(Collections.singletonList("second"));
            fail("addAll should throw IllegalStateException when the list already contains an element");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
