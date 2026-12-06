package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SingletonList containing a single element "foo"
        SingletonList<String> singleton = new SingletonList<>("foo");

        // 1. Collection size 1 with matching element -> should return true
        Collection<String> matching = Collections.singletonList("foo");
        assertTrue("containsAll should return true for matching singleton collection",
                singleton.containsAll(matching));

        // 2. Collection size 1 with non‑matching element -> should return false
        Collection<String> nonMatching = Collections.singletonList("bar");
        assertFalse("containsAll should return false for non‑matching singleton collection",
                singleton.containsAll(nonMatching));

        // 3. Empty collection -> should return false (size != 1)
        Collection<String> empty = Collections.emptyList();
        assertFalse("containsAll should return false for empty collection",
                singleton.containsAll(empty));

        // 4. Collection size > 1 -> should return false regardless of contents
        Collection<String> larger = Arrays.asList("foo", "bar");
        assertFalse("containsAll should return false for collection size > 1",
                singleton.containsAll(larger));
    }
}
