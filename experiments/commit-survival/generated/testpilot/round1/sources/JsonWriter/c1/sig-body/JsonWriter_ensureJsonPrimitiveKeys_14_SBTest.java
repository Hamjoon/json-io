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
        assertTrue("All keys are strings, expected true", JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Case 2: map contains a non‑String key -> should return false
        Map<Object, Object> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("validKey", "value");
        mixedKeyMap.put(42, "numericKey"); // non‑String key
        assertFalse("Map contains a non‑String key, expected false", JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }
}
