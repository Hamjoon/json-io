package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonMap_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a SingletonMap with a known key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);

        // Act: obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Assert: the set contains exactly one entry
        assertEquals("Entry set should contain exactly one element", 1, entrySet.size());

        // The entry should be present and have the correct key and value
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        Map.Entry<String, Integer> entry = it.next();
        assertEquals("Entry key should match", "key", entry.getKey());
        assertEquals("Entry value should match", Integer.valueOf(42), entry.getValue());

        // No further elements
        assertFalse("Iterator should have no further elements", it.hasNext());
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // The entry set should report containment correctly
        assertTrue("Entry set should contain the entry", entrySet.contains(entry));

        // The entry set should be unmodifiable – remove should throw UnsupportedOperationException
        try {
            entrySet.remove(entry);
            fail("Removing from entrySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The iterator's remove should also throw UnsupportedOperationException
        Iterator<Map.Entry<String, Integer>> it2 = entrySet.iterator();
        it2.next(); // advance to the sole element
        try {
            it2.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The entry set's toArray should contain the same entry
        Object[] array = entrySet.toArray();
        assertEquals("toArray should return an array of size 1", 1, array.length);
        assertSame("Array element should be the same entry object", entry, array[0]);
    }
}
