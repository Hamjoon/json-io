package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#ensureJsonPrimitiveKeys(Map)}.
 */
public class JsonWriter_ensureJsonPrimitiveKeys_14_SDTest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Map with only String keys – should return true
        Map<String, Integer> stringKeyMap = new LinkedHashMap<>();
        stringKeyMap.put("first", 1);
        stringKeyMap.put("second", 2);
        assertTrue("All keys are Strings, method should return true",
                JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Map with a non‑String key (Integer) – should return false
        Map<Object, Integer> mixedKeyMap = new LinkedHashMap<>();
        mixedKeyMap.put("alpha", 10);
        mixedKeyMap.put(42, 20);               // non‑String key
        assertFalse("Map contains a non‑String key, method should return false",
                JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));

        // Map with a null key – should also return false (null is not a String)
        Map<Object, Integer> nullKeyMap = new LinkedHashMap<>();
        nullKeyMap.put(null, 5);
        assertFalse("Map contains a null key, method should return false",
                JsonWriter.ensureJsonPrimitiveKeys(nullKeyMap));
    }
}
