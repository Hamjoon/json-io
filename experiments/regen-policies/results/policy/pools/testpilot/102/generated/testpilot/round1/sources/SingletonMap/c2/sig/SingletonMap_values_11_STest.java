package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;

/**
 * Tests for {@link SingletonMap#values()}.
 */
public class SingletonMap_values_11_STest {

    @Test
    public void testValues() {
        // Arrange: create a SingletonMap with a known key/value pair
        String key = "onlyKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act: retrieve the values collection
        Collection<Integer> values = map.values();

        // Assert: the collection is not null
        assertNotNull("values() should not return null", values);

        // Assert: the collection contains exactly one element
        assertEquals("values() should contain exactly one element", 1, values.size());

        // Assert: the element is the expected value
        Iterator<Integer> it = values.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        Integer retrieved = it.next();
        assertEquals("The value returned by iterator should match the map's value", value, retrieved);
        assertFalse("Iterator should have no further elements", it.hasNext());

        // Assert: the collection is unmodifiable (attempting to add should throw)
        try {
            values.add(99);
            fail("values() collection should be unmodifiable and throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Assert: the collection is unmodifiable (attempting to remove should throw)
        try {
            values.remove(value);
            fail("values() collection should be unmodifiable and throw UnsupportedOperationException on remove");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
