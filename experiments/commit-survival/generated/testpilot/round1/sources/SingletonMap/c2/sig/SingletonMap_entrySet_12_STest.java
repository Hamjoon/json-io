package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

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

        // The entry should be the one we put in
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        Map.Entry<String, Integer> entry = it.next();
        assertEquals("Entry key should match", key, entry.getKey());
        assertEquals("Entry value should match", value, entry.getValue());

        // No more elements
        assertFalse("Iterator should have no more elements", it.hasNext());

        // The set should contain the entry we retrieved
        assertTrue("Entry set should contain the entry", entrySet.contains(entry));

        // The entry set should be unmodifiable – attempts to add/remove should throw
        try {
            entrySet.add(new Map.Entry<String, Integer>() {
                @Override public String getKey() { return "other"; }
                @Override public Integer getValue() { return 0; }
                @Override public Integer setValue(Integer value) { return null; }
            });
            fail("entrySet.add should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        try {
            entrySet.remove(entry);
            fail("entrySet.remove should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        // The iterator's remove operation should also be unsupported
        Iterator<Map.Entry<String, Integer>> it2 = entrySet.iterator();
        it2.next(); // move to the sole element
        try {
            it2.remove();
            fail("Iterator.remove should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }
}
