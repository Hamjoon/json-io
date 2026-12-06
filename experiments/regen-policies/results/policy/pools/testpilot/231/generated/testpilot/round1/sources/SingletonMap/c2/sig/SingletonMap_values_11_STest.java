package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;

public class SingletonMap_values_11_STest {

    @Test
    public void testValues() {
        // Arrange: create a SingletonMap with a known key/value pair
        String key = "onlyKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act: retrieve the values collection
        Collection<Integer> values = map.values();

        // Assert: collection size is exactly one
        assertEquals("SingletonMap.values() should contain exactly one element", 1, values.size());

        // Assert: the collection contains the expected value
        assertTrue("SingletonMap.values() should contain the stored value", values.contains(value));

        // Assert: Hamcrest matcher for exact content order (only one element)
        assertThat(values, Matchers.contains(value));

        // Assert: iterator behavior
        Iterator<Integer> it = values.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("Iterator should return the stored value", value, it.next());
        assertFalse("Iterator should be exhausted after one element", it.hasNext());

        // Assert: the collection is unmodifiable (add should throw UnsupportedOperationException)
        try {
            values.add(999);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Assert: remove via iterator also throws UnsupportedOperationException
        it = values.iterator();
        it.next(); // move to the element
        try {
            it.remove();
            fail("Removing via iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
