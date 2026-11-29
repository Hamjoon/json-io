package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;

public class SingletonMap_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Create a SingletonMap with a known key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The set should contain exactly one entry
        assertEquals("Entry set size should be 1", 1, entrySet.size());

        // The entry should have the expected key and value
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        assertEquals("Entry key should match", "key", entry.getKey());
        assertEquals("Entry value should match", Integer.valueOf(42), entry.getValue());

        // The set should report containing the entry
        assertTrue("Entry set should contain the entry", entrySet.contains(entry));

        // The entry set should be unmodifiable – attempts to add should throw
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("other", 99));
            fail("Adding to the entry set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // The iterator's remove operation should also be unsupported
        try {
            entrySet.iterator().remove();
            fail("Removing via iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
