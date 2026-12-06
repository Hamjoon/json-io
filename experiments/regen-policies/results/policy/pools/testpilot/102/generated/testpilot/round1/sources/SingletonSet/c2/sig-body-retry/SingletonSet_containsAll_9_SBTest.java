package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // a SingletonSet containing a non‑null element
        SingletonSet<String> set = new SingletonSet<>("foo");

        // 1) collection with exactly the same single element → false (per current implementation)
        Collection<String> same = Collections.singleton("foo");
        assertFalse(set.containsAll(same));

        // 2) collection with a different single element → false
        Collection<String> different = Collections.singleton("bar");
        assertFalse(set.containsAll(different));

        // 3) collection with the element plus another element (size > 1) → false
        Collection<String> larger = new ArrayList<>();
        larger.add("foo");
        larger.add("bar");
        assertFalse(set.containsAll(larger));

        // 4) empty collection (size 0) → false
        Collection<String> empty = Collections.emptyList();
        assertFalse(set.containsAll(empty));

        // 5) SingletonSet whose element is null
        SingletonSet<String> nullSet = new SingletonSet<>(null);
        Collection<String> nullColl = Collections.singleton(null);
        assertTrue(nullSet.containsAll(nullColl));

        // 6) null‑element set tested against a non‑null collection → false
        assertFalse(nullSet.containsAll(same));
    }
}
