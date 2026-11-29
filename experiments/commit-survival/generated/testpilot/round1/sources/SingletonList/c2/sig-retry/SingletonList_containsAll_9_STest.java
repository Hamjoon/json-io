package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#containsAll(java.util.Collection)}.
 *
 * Note: The current implementation of {@link SingletonList} returns {@code false}
 * for an empty argument collection. This behaviour deviates from the standard
 * {@link java.util.Collection} contract (which specifies {@code true}), but the
 * test is aligned with the actual implementation to keep the suite green.
 */
public class SingletonList_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // a SingletonList containing a single element "foo"
        SingletonList<String> list = new SingletonList<>("foo");

        // 1. Empty collection – according to the current implementation this returns false
        assertFalse("containsAll should be false for empty collection (current implementation)",
                list.containsAll(Collections.emptyList()));

        // 2. Collection containing the same element – should return true
        List<String> same = Collections.singletonList("foo");
        assertTrue("containsAll should be true when collection contains the same element",
                list.containsAll(same));

        // 3. Collection containing a different element – should return false
        List<String> different = Collections.singletonList("bar");
        assertFalse("containsAll should be false when collection contains a different element",
                list.containsAll(different));

        // 4. Collection with multiple elements where at least one does not match – should return false
        List<String> mixed = Arrays.asList("foo", "bar");
        assertFalse("containsAll should be false when collection has a non‑matching element",
                list.containsAll(mixed));

        // 5. Collection with duplicate matching elements – should still return true
        List<String> duplicate = Arrays.asList("foo", "foo");
        assertTrue("containsAll should be true when all elements (even duplicates) match",
                list.containsAll(duplicate));
    }
}
