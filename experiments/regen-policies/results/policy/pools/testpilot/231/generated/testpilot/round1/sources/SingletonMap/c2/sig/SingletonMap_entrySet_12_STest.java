package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

public class SingletonMap_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a SingletonMap with a known key/value pair
        String key = "testKey";
        Integer value = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act: obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Assert: the set contains exactly one entry
        assertEquals("Entry set should contain exactly one element", 1, entrySet.size());

        // Retrieve the entry via iterator
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        assertTrue("Iterator should have a next element", iterator.hasNext());
        Map.Entry<String, Integer> entry = iterator.next();

        // Verify key and value of the entry
        assertEquals("Entry key should match the map key", key, entry.getKey());
        assertEquals("Entry value should match the map value", value, entry.getValue());

        // The iterator should now be exhausted
        assertFalse("Iterator should have no further elements", iterator.hasNext());

        // The entry set should contain the retrieved entry
        assertTrue("Entry set should contain the entry", entrySet.contains(entry));

        // Verify that the entry set is unmodifiable (remove via iterator throws)
        try {
            iterator = entrySet.iterator();
            iterator.next();
            iterator.remove();
            fail("Expected UnsupportedOperationException when removing from entry set iterator");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }

        // Verify that direct removal from the set also throws
        try {
            entrySet.remove(entry);
            fail("Expected UnsupportedOperationException when removing directly from entry set");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }

        // Verify toArray returns an array of length 1 containing the entry
        Object[] array = entrySet.toArray();
        assertEquals("toArray should return an array of length 1", 1, array.length);
        assertSame("Array element should be the same entry object", entry, array[0]);
    }
}
