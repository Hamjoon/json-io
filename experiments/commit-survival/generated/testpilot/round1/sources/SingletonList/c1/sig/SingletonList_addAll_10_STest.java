package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAll() {
        // ---- Scenario 1: addAll on an empty SingletonList ----
        SingletonList<String> emptyList = new SingletonList<>();
        Collection<String> oneItem = Collections.singletonList("first");
        boolean resultEmpty = emptyList.addAll(oneItem);
        assertTrue("addAll should return true when collection is non‑empty", resultEmpty);
        assertEquals("Size should be 1 after adding a single element", 1, emptyList.size());
        assertEquals("Element should be the one added", "first", emptyList.get(0));

        // ---- Scenario 2: addAll on a non‑empty SingletonList ----
        // start with a list that already contains one element
        SingletonList<String> list = new SingletonList<>();
        list.add("initial");   // SingletonList supports add for the first element
        // now add a collection with multiple elements
        List<String> manyItems = Arrays.asList("second", "third", "fourth");
        boolean resultMany = list.addAll(manyItems);
        assertTrue("addAll should return true when collection is non‑empty", resultMany);
        // After adding, the list should contain all four elements in order
        List<String> expected = Arrays.asList("initial", "second", "third", "fourth");
        assertEquals("Size should reflect all added elements", expected.size(), list.size());
        assertEquals("Elements should be in the expected order", expected, list);
    }
}
