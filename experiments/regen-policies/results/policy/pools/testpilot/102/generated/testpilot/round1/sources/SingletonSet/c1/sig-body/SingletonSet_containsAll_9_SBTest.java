package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;
import java.util.Arrays;

public class SingletonSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SingletonSet containing the element "foo"
        SingletonSet<String> singletonSet = new SingletonSet<>("foo");

        // Collection with exactly the same single element – should return true
        Collection<String> matchingSingle = Collections.singleton("foo");
        assertTrue("SingletonSet should contain all of a matching single-element collection",
                singletonSet.containsAll(matchingSingle));

        // Collection with a different single element – should return false
        Collection<String> nonMatchingSingle = Collections.singleton("bar");
        assertFalse("SingletonSet should not contain all of a non‑matching single-element collection",
                singletonSet.containsAll(nonMatchingSingle));

        // Collection with more than one element – should return false even if it contains the element
        Collection<String> multiElement = Arrays.asList("foo", "bar");
        assertFalse("SingletonSet should not contain all of a multi‑element collection",
                singletonSet.containsAll(multiElement));

        // Empty collection – should return false because size() != 1
        Collection<String> empty = Collections.emptySet();
        assertFalse("SingletonSet should not contain all of an empty collection",
                singletonSet.containsAll(empty));
    }
}
