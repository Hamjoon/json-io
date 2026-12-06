package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SingletonMap_entrySet_12_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // -----------------------------------------------------------------
        // 1. When the map is in its un‑initialized state the entrySet must be empty
        // -----------------------------------------------------------------
        SingletonMap<String, Integer> map = new SingletonMap<>();
        Set<Map.Entry<String, Integer>> emptySet = map.entrySet();
        assertTrue("entrySet should be empty when key is UNINITIALIZED", emptySet.isEmpty());

        // -----------------------------------------------------------------
        // 2. Populate the map via reflection (the class stores the key/value in
        //    private fields named 'key' and 'value')
        // -----------------------------------------------------------------
        Field keyField = SingletonMap.class.getDeclaredField("key");
        keyField.setAccessible(true);
        Field valueField = SingletonMap.class.getDeclaredField("value");
        valueField.setAccessible(true);

        keyField.set(map, "answer");
        valueField.set(map, 42);

        // -----------------------------------------------------------------
        // 3. entrySet must now contain exactly one entry with the supplied key/value
        // -----------------------------------------------------------------
        Set<Map.Entry<String, Integer>> singletonSet = map.entrySet();
        assertEquals("entrySet should contain exactly one entry after initialization", 1, singletonSet.size());

        Map.Entry<String, Integer> entry = singletonSet.iterator().next();
        assertEquals("Key of the entry must match the map's key", "answer", entry.getKey());
        assertEquals("Value of the entry must match the map's value", Integer.valueOf(42), entry.getValue());

        // -----------------------------------------------------------------
        // 4. setValue on the entry must update the underlying map and return the old value
        // -----------------------------------------------------------------
        Integer oldValue = entry.setValue(99);
        assertEquals("setValue must return the previous value", Integer.valueOf(42), oldValue);
        assertEquals("Map must reflect the new value after setValue", Integer.valueOf(99), map.get("answer"));
        assertEquals("Entry must reflect the new value after setValue", Integer.valueOf(99), entry.getValue());
    }
}
