package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;

public class SingletonMap_values_11_STest {

    @Test
    public void testValues() {
        // Arrange: create a SingletonMap with a known key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);

        // Act: obtain the values collection
        Collection<Integer> values = map.values();

        // Assert: the collection contains exactly one element, the value we put in
        assertEquals("values() should contain exactly one element", 1, values.size());
        assertTrue("values() should contain the stored value", values.contains(42));

        // The collection returned by values() should be unmodifiable.
        // Attempting to add a new element must throw UnsupportedOperationException.
        try {
            values.add(99);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Removing via iterator should also throw UnsupportedOperationException.
        Iterator<Integer> it = values.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        it.next(); // move to the sole element
        try {
            it.remove();
            fail("Removing via iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
