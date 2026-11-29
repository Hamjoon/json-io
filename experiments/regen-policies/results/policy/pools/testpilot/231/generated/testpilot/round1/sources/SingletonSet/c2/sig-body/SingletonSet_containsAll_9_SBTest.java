package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: a SingletonSet containing the element "alpha"
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Act & Assert: collection with the same single element -> true
        Collection<String> same = Collections.singleton("alpha");
        assertTrue("containsAll should return true for a collection with the same single element", set.containsAll(same));

        // Act & Assert: collection with a different single element -> false
        Collection<String> different = Collections.singleton("beta");
        assertFalse("containsAll should return false for a collection with a different single element", set.containsAll(different));

        // Act & Assert: collection with more than one element (including the correct one) -> false
        Collection<String> larger = Arrays.asList("alpha", "beta");
        assertFalse("containsAll should return false for a collection larger than one element", set.containsAll(larger));

        // Act & Assert: empty collection -> false
        Collection<String> empty = Collections.emptyList();
        assertFalse("containsAll should return false for an empty collection", set.containsAll(empty));
    }
}
