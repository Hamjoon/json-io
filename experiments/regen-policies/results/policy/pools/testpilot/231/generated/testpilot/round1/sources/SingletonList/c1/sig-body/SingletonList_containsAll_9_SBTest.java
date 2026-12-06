package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Collections;
import java.util.Arrays;

public class SingletonList_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // SingletonList containing a single element "foo"
        SingletonList<String> list = new SingletonList<>("foo");

        // 1. Collection size 1 with the same element -> should be true
        Collection<String> sameElement = Collections.singleton("foo");
        assertTrue("containsAll should return true for a single matching element", list.containsAll(sameElement));

        // 2. Collection size 1 with a different element -> should be false
        Collection<String> differentElement = Collections.singleton("bar");
        assertFalse("containsAll should return false for a single non‑matching element", list.containsAll(differentElement));

        // 3. Collection size > 1 -> should be false regardless of contents
        Collection<String> multipleElements = Arrays.asList("foo", "bar");
        assertFalse("containsAll should return false for collections larger than one element", list.containsAll(multipleElements));

        // 4. Empty collection -> should be false (size != 1)
        Collection<String> empty = Collections.emptyList();
        assertFalse("containsAll should return false for an empty collection", list.containsAll(empty));
    }
}
