package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#ensureJsonPrimitiveKeys(Map)}.
 */
public class JsonWriter_ensureJsonPrimitiveKeys_14_SBDTest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Case 1: All keys are Strings – should return true
        Map<String, Integer> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        assertTrue("All keys are Strings, expected true", JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Case 2: At least one key is not a String – should return false
        Map<Object, Integer> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("three", 3);
        mixedKeyMap.put(4, 4); // non‑String key
        assertFalse("Map contains a non‑String key, expected false", JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }
}
