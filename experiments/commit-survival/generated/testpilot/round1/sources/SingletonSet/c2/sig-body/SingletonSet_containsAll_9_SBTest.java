package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link SingletonSet#containsAll(java.util.Collection)}.
 */
public class SingletonSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: a SingletonSet containing a single element
        String element = "testElement";
        SingletonSet<String> singletonSet = new SingletonSet<>(element);

        // Act & Assert: collection with exactly the same single element -> true
        Set<String> matchingSingleton = Collections.singleton(element);
        assertTrue("containsAll should return true for a collection of size 1 that contains the element",
                singletonSet.containsAll(matchingSingleton));

        // Act & Assert: empty collection -> false
        Set<String> emptySet = Collections.emptySet();
        assertFalse("containsAll should return false for an empty collection",
                singletonSet.containsAll(emptySet));

        // Act & Assert: collection of size 1 with a different element -> false
        Set<String> differentSingleton = Collections.singleton("differentElement");
        assertFalse("containsAll should return false when the collection contains a different element",
                singletonSet.containsAll(differentSingleton));

        // Act & Assert: collection of size >1 that includes the element -> false
        List<String> largerList = Arrays.asList(element, "anotherElement");
        assertFalse("containsAll should return false for collections larger than size 1 even if they contain the element",
                singletonSet.containsAll(largerList));
    }
}
