package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonList#containsAll(java.util.Collection)}.
 */
public class SingletonList_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SingletonList containing a single element "alpha"
        SingletonList<String> singleton = new SingletonList<>("alpha");

        // 1. Collection with exactly one matching element -> should return true
        assertTrue("containsAll should return true for a single matching element",
                singleton.containsAll(Collections.singleton("alpha")));

        // 2. Collection with exactly one non‑matching element -> should return false
        assertFalse("containsAll should return false for a single non‑matching element",
                singleton.containsAll(Collections.singleton("beta")));

        // 3. Collection with more than one element -> should return false
        List<String> many = Arrays.asList("alpha", "beta");
        assertFalse("containsAll should return false for a collection larger than one",
                singleton.containsAll(many));

        // 4. Empty collection -> should return false (size != 1)
        assertFalse("containsAll should return false for an empty collection",
                singleton.containsAll(Collections.emptyList()));
    }
}
