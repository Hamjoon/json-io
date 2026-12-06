package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#ensureJsonPrimitiveKeys(Map)}.
 */
public class JsonWriter_ensureJsonPrimitiveKeys_14_SDTest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // 1. Map with only String keys – should return true
        Map<String, Integer> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        assertTrue("All keys are Strings, method should return true",
                JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // 2. Map with a non‑String key (Integer) – should return false
        Map<Object, Integer> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("three", 3);
        mixedKeyMap.put(4, 4);               // non‑String key
        assertFalse("Map contains a non‑String key, method should return false",
                JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));

        // 3. Empty map – should return true (no keys to violate the rule)
        Map<Object, Object> emptyMap = new HashMap<>();
        assertTrue("Empty map should be considered to have only primitive keys",
                JsonWriter.ensureJsonPrimitiveKeys(emptyMap));

        // 4. Null map – the implementation treats null as trivially true
        assertTrue("Null map should be treated as having only primitive keys",
                JsonWriter.ensureJsonPrimitiveKeys(null));
    }
}
