package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAll() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // Prepare a collection with a single element
        Collection<String> toAdd = Arrays.asList("first");

        // addAll should return true and the element should be stored in the list
        boolean result = list.addAll(toAdd);
        assertTrue("addAll should return true when adding a non‑empty collection to an empty SingletonList", result);
        assertEquals("SingletonList should contain exactly one element after addAll", 1, list.size());
        assertEquals("The element stored should be the one added", "first", list.get(0));

        // Adding another collection with a single element should replace the existing element
        Collection<String> secondAdd = Arrays.asList("second");
        boolean secondResult = list.addAll(secondAdd);
        assertTrue("addAll should return true when replacing the existing element", secondResult);
        assertEquals("SingletonList should still contain exactly one element after replacement", 1, list.size());
        assertEquals("The element should be replaced by the new one", "second", list.get(0));

        // Adding an empty collection should return false and leave the list unchanged
        Collection<String> emptyAdd = Arrays.asList();
        boolean emptyResult = list.addAll(emptyAdd);
        assertFalse("addAll should return false when adding an empty collection", emptyResult);
        assertEquals("SingletonList should still contain the previous element after adding empty collection", "second", list.get(0));
    }
}
