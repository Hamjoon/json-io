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
        // Case 1: all keys are JSON‑primitive (String) – should return true
        Map<String, Integer> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        assertTrue("Map with only String keys must be reported as having JSON‑primitive keys",
                JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Case 2: at least one key is not a JSON‑primitive (Object) – should return false
        Map<Object, Integer> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("three", 3);               // primitive key
        mixedKeyMap.put(new Object(), 4);          // non‑primitive key
        assertFalse("Map containing a non‑primitive key must be reported as not having JSON‑primitive keys",
                JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }
}
