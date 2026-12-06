package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#containsAll(Collection)}.
 */
public class SingletonList_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SingletonList containing a single element "foo"
        SingletonList<String> singleton = new SingletonList<>("foo");

        // 1. Collection size 1 with the same element -> should return true
        Collection<String> matching = Collections.singleton("foo");
        assertTrue("containsAll should return true for a matching singleton collection",
                singleton.containsAll(matching));

        // 2. Collection size 1 with a different element -> should return false
        Collection<String> nonMatching = Collections.singleton("bar");
        assertFalse("containsAll should return false for a non‑matching singleton collection",
                singleton.containsAll(nonMatching));

        // 3. Collection size > 1 -> should return false regardless of contents
        List<String> larger = Arrays.asList("foo", "bar");
        assertFalse("containsAll should return false for collections larger than size 1",
                singleton.containsAll(larger));

        // 4. Empty collection -> should return false (size != 1)
        Collection<String> empty = Collections.emptyList();
        assertFalse("containsAll should return false for an empty collection",
                singleton.containsAll(empty));
    }
}
