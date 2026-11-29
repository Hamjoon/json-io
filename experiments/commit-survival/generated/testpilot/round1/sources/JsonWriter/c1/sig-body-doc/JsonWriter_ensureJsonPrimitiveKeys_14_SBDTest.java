package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class JsonWriter_ensureJsonPrimitiveKeys_14_SBDTest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // 1. Empty map should be considered having only primitive (String) keys
        Map<Object, Object> emptyMap = new HashMap<>();
        assertTrue("Empty map should return true", JsonWriter.ensureJsonPrimitiveKeys(emptyMap));

        // 2. Map with only String keys should return true
        Map<Object, Object> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        assertTrue("Map with only String keys should return true", JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // 3. Map with a non‑String key should return false
        Map<Object, Object> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("alpha", "a");
        mixedKeyMap.put(42, "answer"); // non‑String key
        assertFalse("Map containing a non‑String key should return false", JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));

        // 4. Ensure the method does not mutate the map
        assertEquals("Map size should remain unchanged after call", 2, mixedKeyMap.size());
        assertTrue("Original non‑String key should still be present", mixedKeyMap.containsKey(42));
    }
}
