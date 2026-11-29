package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.Collections;

public class SingletonMap_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Create a SingletonMap with a single key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The set should contain exactly one entry
        assertEquals("Entry set size should be 1", 1, entrySet.size());

        // The entry should have the expected key and value
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        assertEquals("Entry key should match", "key", entry.getKey());
        assertEquals("Entry value should match", Integer.valueOf(42), entry.getValue());

        // The entry set should be unmodifiable – attempts to add should throw
        try {
            entrySet.add(Collections.singletonMap("other", 99).entrySet().iterator().next());
            fail("Adding to entrySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The iterator's remove operation should also be unsupported
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        it.next(); // move to the only element
        try {
            it.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The entry itself should allow setValue – verify it updates the map correctly
        Integer oldValue = entry.setValue(100);
        assertEquals("setValue should return the previous value", Integer.valueOf(42), oldValue);
        assertEquals("Entry value should be updated to 100", Integer.valueOf(100), entry.getValue());
        assertEquals("Map should reflect the updated value", Integer.valueOf(100), map.get("key"));
    }
}
