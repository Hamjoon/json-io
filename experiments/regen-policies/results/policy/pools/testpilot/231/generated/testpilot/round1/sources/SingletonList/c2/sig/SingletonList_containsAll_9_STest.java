package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class SingletonList_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SingletonList containing a single element "alpha"
        SingletonList<String> singleton = new SingletonList<>("alpha");

        // 1. Empty collection -> should be true
        Collection<String> empty = Collections.emptyList();
        assertTrue("containsAll should return true for empty collection", singleton.containsAll(empty));

        // 2. Collection containing the same single element -> true
        Collection<String> same = Collections.singletonList("alpha");
        assertTrue("containsAll should return true when collection contains the same element", singleton.containsAll(same));

        // 3. Collection containing a different element -> false
        Collection<String> different = Collections.singletonList("beta");
        assertFalse("containsAll should return false when collection contains a different element", singleton.containsAll(different));

        // 4. Collection with multiple elements where all match the singleton element -> true
        Collection<String> allMatch = Arrays.asList("alpha", "alpha", "alpha");
        assertTrue("containsAll should return true when all elements match the singleton", singleton.containsAll(allMatch));

        // 5. Collection with mixed matching and non‑matching elements -> false
        Collection<String> mixed = Arrays.asList("alpha", "beta");
        assertFalse("containsAll should return false when collection has any non‑matching element", singleton.containsAll(mixed));
    }
}
