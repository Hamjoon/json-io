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
        // Map with only String keys – should be true
        Map<String, Integer> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        assertTrue("All keys are Strings", JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        // Map with Number, Boolean and Character keys – should be true
        Map<Object, String> mixedPrimitiveKeyMap = new HashMap<>();
        mixedPrimitiveKeyMap.put(42, "answer");               // Number
        mixedPrimitiveKeyMap.put(Boolean.TRUE, "true");      // Boolean
        mixedPrimitiveKeyMap.put('c', "char");               // Character
        mixedPrimitiveKeyMap.put(null, "nullKey");          // null is allowed
        assertTrue("All keys are JSON primitives (Number, Boolean, Character, null)",
                JsonWriter.ensureJsonPrimitiveKeys(mixedPrimitiveKeyMap));

        // Map with a non‑primitive key (custom object) – should be false
        Map<Object, String> nonPrimitiveKeyMap = new HashMap<>();
        nonPrimitiveKeyMap.put(new Object(), "object");
        assertFalse("Contains a non‑primitive key (Object)", JsonWriter.ensureJsonPrimitiveKeys(nonPrimitiveKeyMap));

        // Map with an array as a key – should be false
        Map<Object, String> arrayKeyMap = new HashMap<>();
        arrayKeyMap.put(new int[]{1, 2, 3}, "array");
        assertFalse("Contains a non‑primitive key (array)", JsonWriter.ensureJsonPrimitiveKeys(arrayKeyMap));

        // Empty map – should be true (no keys to violate the rule)
        Map<Object, String> emptyMap = new HashMap<>();
        assertTrue("Empty map has no non‑primitive keys", JsonWriter.ensureJsonPrimitiveKeys(emptyMap));
    }
}
