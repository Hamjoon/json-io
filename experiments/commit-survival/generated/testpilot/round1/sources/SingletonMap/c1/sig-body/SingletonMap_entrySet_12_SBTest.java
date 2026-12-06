package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

public class SingletonMap_entrySet_12_SBTest {

    @Test
    public void testEntrySet() {
        // 1. Create an empty SingletonMap and verify entrySet is empty
        SingletonMap<String, String> map = new SingletonMap<>();
        Set<Map.Entry<String, String>> emptySet = map.entrySet();
        assertTrue("Entry set should be empty before any put", emptySet.isEmpty());

        // 2. Add a single entry
        map.put("key1", "value1");

        // 3. Verify entrySet now contains exactly one entry
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals("Entry set should contain exactly one element after put", 1, entrySet.size());

        // 4. Retrieve the entry and check its key and value
        Map.Entry<String, String> entry = entrySet.iterator().next();
        assertEquals("Entry key should match the inserted key", "key1", entry.getKey());
        assertEquals("Entry value should match the inserted value", "value1", entry.getValue());

        // 5. Test setValue – it should return the old value and update the map
        String oldValue = entry.setValue("newValue1");
        assertEquals("setValue should return the previous value", "value1", oldValue);
        assertEquals("Entry value should be updated after setValue", "newValue1", entry.getValue());
        assertEquals("Map should reflect the updated value", "newValue1", map.get("key1"));

        // 6. Ensure entrySet still reports a single element after mutation
        Set<Map.Entry<String, String>> afterMutationSet = map.entrySet();
        assertEquals("Entry set should still contain exactly one element after mutation", 1, afterMutationSet.size());
        Map.Entry<String, String> afterEntry = afterMutationSet.iterator().next();
        assertEquals("Key after mutation should remain unchanged", "key1", afterEntry.getKey());
        assertEquals("Value after mutation should be the new value", "newValue1", afterEntry.getValue());
    }
}
