package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#containsAll(Collection)}.
 */
public class SingletonList_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // a SingletonList containing a single element "alpha"
        SingletonList<String> singleton = new SingletonList<>("alpha");

        // 1) collection size == 1 and element is present → true
        Collection<String> oneMatch = Collections.singleton("alpha");
        assertTrue("containsAll should return true when the single element matches",
                singleton.containsAll(oneMatch));

        // 2) collection size == 1 but element is different → false
        Collection<String> oneMismatch = Collections.singleton("beta");
        assertFalse("containsAll should return false when the single element does not match",
                singleton.containsAll(oneMismatch));

        // 3) collection size > 1 → false (regardless of contents)
        Collection<String> many = new ArrayList<>();
        many.add("alpha");
        many.add("beta");
        assertFalse("containsAll should return false for collections larger than one element",
                singleton.containsAll(many));

        // 4) empty collection → false (size != 1)
        Collection<String> empty = Collections.emptyList();
        assertFalse("containsAll should return false for empty collections",
                singleton.containsAll(empty));
    }
}
