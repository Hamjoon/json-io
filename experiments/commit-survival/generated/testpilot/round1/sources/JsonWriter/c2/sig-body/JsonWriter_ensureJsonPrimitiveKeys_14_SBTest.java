package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class JsonWriter_ensureJsonPrimitiveKeys_14_SBTest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Case 1: all keys are Strings -> should return true
        Map<String, Object> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", "second");
        assertTrue("All keys are Strings, expected true", JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Case 2: at least one key is not a String -> should return false
        Map<Object, Object> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("valid", "value");
        mixedKeyMap.put(42, "numeric key"); // non‑String key
        assertFalse("Map contains a non‑String key, expected false", JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));

        // Ensure the method does not mutate the map
        assertEquals("Map size should remain unchanged after call", 2, mixedKeyMap.size());
        assertTrue("Original String key must still be present", mixedKeyMap.containsKey("valid"));
        assertTrue("Original Integer key must still be present", mixedKeyMap.containsKey(42));
    }
}
