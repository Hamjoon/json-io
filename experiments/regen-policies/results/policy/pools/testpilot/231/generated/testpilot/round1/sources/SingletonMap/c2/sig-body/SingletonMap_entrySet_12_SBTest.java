package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

public class SingletonMap_entrySet_12_SBTest {

    @Test
    public void testEntrySet() {
        // Create an empty SingletonMap and verify that entrySet is empty
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        Set<Map.Entry<String, Integer>> emptySet = emptyMap.entrySet();
        assertTrue("entrySet should be empty when map is uninitialized", emptySet.isEmpty());

        // Populate the map with a single entry
        emptyMap.put("one", 1);

        // Retrieve the entry set and verify it contains exactly one entry
        Set<Map.Entry<String, Integer>> set = emptyMap.entrySet();
        assertEquals("entrySet should contain exactly one element after put", 1, set.size());

        // Extract the sole entry
        Map.Entry<String, Integer> entry = set.iterator().next();

        // Verify key and value are as expected
        assertEquals("Key of the entry should be the one that was put", "one", entry.getKey());
        assertEquals("Value of the entry should be the one that was put", Integer.valueOf(1), entry.getValue());

        // Test setValue – it should update the map and return the old value
        Integer oldValue = entry.setValue(2);
        assertEquals("setValue should return the previous value", Integer.valueOf(1), oldValue);
        assertEquals("Entry value should be updated to the new value", Integer.valueOf(2), entry.getValue());
        assertEquals("Map should reflect the updated value", Integer.valueOf(2), emptyMap.get("one"));
    }
}
