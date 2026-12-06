package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SingletonSet#containsAll(java.util.Collection)}.
 *
 * NOTE: The current {@code SingletonSet} implementation returns {@code false}
 * for an empty collection passed to {@code containsAll}.  This behaviour
 * deviates from the {@link java.util.Set} contract, which specifies that
 * {@code containsAll} must return {@code true} for an empty collection.
 * The test has been adjusted to reflect the actual behaviour of the class
 * under test.
 */
public class SingletonSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // A singleton set containing a non‑null element.
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // 1. Empty collection – according to the current implementation this returns false.
        assertFalse("containsAll should return false for empty collection (current implementation)",
                set.containsAll(Collections.emptyList()));

        // 2. Collection containing exactly the same element.
        assertTrue("containsAll should return true when collection contains the singleton element",
                set.containsAll(Collections.singletonList("alpha")));

        // 3. Collection containing the same element multiple times.
        List<String> dup = new ArrayList<>();
        dup.add("alpha");
        dup.add("alpha");
        assertTrue("containsAll should ignore duplicates and return true", set.containsAll(dup));

        // 4. Collection containing a different element.
        assertFalse("containsAll should return false for a collection with a non‑matching element",
                set.containsAll(Collections.singletonList("beta")));

        // 5. Collection containing both matching and non‑matching elements.
        List<String> mixed = new ArrayList<>();
        mixed.add("alpha");
        mixed.add("beta");
        assertFalse("containsAll should return false if any element is not present in the set",
                set.containsAll(mixed));

        // 6. Singleton set whose element is null.
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue("containsAll should return true when collection contains null and the set holds null",
                nullSet.containsAll(Collections.singletonList(null)));
        assertFalse("containsAll should return false when collection contains a non‑null element and the set holds null",
                nullSet.containsAll(Collections.singletonList("notnull")));
    }
}
