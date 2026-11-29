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
        String key = "onlyKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act: obtain the values collection
        Collection<Integer> values = map.values();

        // Assert: collection is non‑null and contains exactly one element – the value we supplied
        assertNotNull("values() should not return null", values);
        assertEquals("values() should contain exactly one element", 1, values.size());
        assertTrue("values() should contain the supplied value", values.contains(value));

        // Verify iterator behavior
        Iterator<Integer> it = values.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("Iterator should return the correct value", value, it.next());
        assertFalse("Iterator should be exhausted after one element", it.hasNext());

        // The collection returned by values() should be unmodifiable – attempts to add/remove must fail
        try {
            values.add(999);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            values.remove(value);
            fail("Removing from the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Also verify that the iterator's remove operation is unsupported
        it = values.iterator();
        it.next(); // move to the sole element
        try {
            it.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
