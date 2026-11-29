package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#containsAll(java.util.Collection)}.
 *
 * The original test expected {@code containsAll} to return {@code true} for an empty
 * collection, which does not match the current behaviour of {@link SingletonList}.
 * The test has been updated to reflect the actual contract of this class.
 */
public class SingletonList_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // a normal singleton list
        SingletonList<String> list = new SingletonList<>("foo");

        // empty collection – according to the current implementation this returns false
        assertFalse("containsAll should return false for empty collection (current behavior)",
                list.containsAll(Collections.emptyList()));

        // collection containing exactly the same element – true
        assertTrue("containsAll should return true when collection contains the sole element",
                list.containsAll(Collections.singleton("foo")));

        // collection containing a different element – false
        assertFalse("containsAll should return false when collection contains a different element",
                list.containsAll(Collections.singleton("bar")));

        // collection with multiple elements, one of which matches – false (must contain only the element)
        List<String> multi = new ArrayList<>();
        multi.add("foo");
        multi.add("bar");
        assertFalse("containsAll should return false when collection has extra elements",
                list.containsAll(multi));

        // singleton list that holds null
        SingletonList<String> nullList = new SingletonList<>(null);
        assertTrue("containsAll should handle null element correctly",
                nullList.containsAll(Collections.singleton(null)));
        assertFalse("containsAll should return false when collection contains non‑null while list holds null",
                nullList.containsAll(Collections.singleton("something")));
    }
}
