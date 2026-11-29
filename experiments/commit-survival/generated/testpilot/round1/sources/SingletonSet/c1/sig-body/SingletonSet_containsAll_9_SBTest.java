package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonSet#containsAll(java.util.Collection)}.
 */
public class SingletonSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: a SingletonSet containing a single element.
        String element = "foo";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act & Assert: true when the collection has exactly one element equal to the set's element.
        assertTrue("Should contain all when collection is a singleton of the same element",
                set.containsAll(Collections.singleton(element)));

        // Act & Assert: false when the collection size is not 1 (even if it contains the element).
        List<String> larger = Arrays.asList(element, "bar");
        assertFalse("Should not contain all when collection size > 1",
                set.containsAll(larger));

        // Act & Assert: false when the collection size is 1 but the element differs.
        assertFalse("Should not contain all when singleton collection has a different element",
                set.containsAll(Collections.singleton("bar")));

        // Act & Assert: false when the collection is empty.
        assertFalse("Should not contain all when collection is empty",
                set.containsAll(Collections.emptySet()));
    }
}
