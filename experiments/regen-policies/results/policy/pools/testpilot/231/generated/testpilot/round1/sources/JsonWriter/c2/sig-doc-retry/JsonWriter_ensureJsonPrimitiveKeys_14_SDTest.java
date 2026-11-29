package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_ensureJsonPrimitiveKeys_14_SDTest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Map with only String keys – should be considered JSON‑primitive keys
        Map<String, Object> stringKeyMap = new HashMap<>();
        stringKeyMap.put("alpha", 1);
        stringKeyMap.put("beta", "value");
        assertTrue("All keys are Strings, method should return true",
                JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Map with a non‑String primitive key (Integer) – should NOT be considered JSON‑primitive keys
        Map<Object, Object> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put(42, "answer");          // Integer key
        mixedKeyMap.put("gamma", "value");      // String key
        assertFalse("Map contains a non‑String key, method should return false",
                JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));

        // Map with a null key – the current implementation treats null as a non‑JSON‑primitive key,
        // therefore the method should return false.
        Map<Object, Object> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "nothing");
        nullKeyMap.put("delta", "value");
        assertFalse("Map contains a null key, method should return false",
                JsonWriter.ensureJsonPrimitiveKeys(nullKeyMap));
    }
}
