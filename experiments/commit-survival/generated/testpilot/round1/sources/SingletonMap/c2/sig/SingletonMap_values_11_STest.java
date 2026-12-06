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

        // Act: obtain the values collection
        Collection<Integer> values = map.values();

        // Assert: collection is non‑null, has size 1 and contains the expected value
        assertNotNull("values() should not return null", values);
        assertEquals("values() should contain exactly one element", 1, values.size());
        assertTrue("values() should contain the map's value", values.contains(value));
        assertThat("values() should contain the exact value in order", values, Matchers.contains(value));

        // Assert: the collection is unmodifiable (add should throw)
        try {
            values.add(999);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Assert: iterator's remove should also throw
        Iterator<Integer> it = values.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        it.next(); // advance to the element
        try {
            it.remove();
            fail("Iterator.remove() on the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
