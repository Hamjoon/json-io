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
        // 1. Empty map – should be considered primitive (no keys to violate the rule)
        Map<Object, Object> emptyMap = new HashMap<>();
        assertTrue("Empty map should return true", JsonWriter.ensureJsonPrimitiveKeys(emptyMap));

        // 2. All keys are Strings – should return true
        Map<Object, Object> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        stringKeyMap.put("three", 3);
        assertTrue("Map with only String keys should return true", JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // 3. Mixed keys – at least one non‑String key should cause false
        Map<Object, Object> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put("alpha", "a");
        mixedKeyMap.put(42, "answer"); // non‑String key
        mixedKeyMap.put('c', "char"); // another non‑String key
        assertFalse("Map containing non‑String keys should return false", JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));

        // 4. Verify the method does not mutate the map (size and contents unchanged)
        int originalSize = mixedKeyMap.size();
        JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap);
        assertEquals("Map size should remain unchanged after method call", originalSize, mixedKeyMap.size());
        assertTrue("Map should still contain key \"alpha\"", mixedKeyMap.containsKey("alpha"));
        assertTrue("Map should still contain key 42", mixedKeyMap.containsKey(42));
        assertTrue("Map should still contain key 'c'", mixedKeyMap.containsKey('c'));
    }
}
