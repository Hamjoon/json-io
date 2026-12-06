package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests for {@link JsonWriter#ensureJsonPrimitiveKeys(Map)}.
 */
public class JsonWriter_ensureJsonPrimitiveKeys_14_STest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // -----------------------------------------------------------------
        // Scenario 1: map already contains only JSON‑primitive keys (String,
        // Number, Boolean). The method should return false and leave the map
        // unchanged.
        // -----------------------------------------------------------------
        Map<Object, Object> primitiveMap = new LinkedHashMap<>();
        primitiveMap.put("stringKey", "value1");
        primitiveMap.put(42, "value2");                     // Integer is a Number (JSON primitive)
        primitiveMap.put(Boolean.TRUE, "value3");          // Boolean is a JSON primitive

        boolean changedPrimitive = JsonWriter.ensureJsonPrimitiveKeys(primitiveMap);

        assertFalse("Method should report no changes for primitive keys", changedPrimitive);
        assertEquals("Map size should remain unchanged", 3, primitiveMap.size());
        assertTrue("Map should still contain the original String key", primitiveMap.containsKey("stringKey"));
        assertTrue("Map should still contain the original Integer key", primitiveMap.containsKey(42));
        assertTrue("Map should still contain the original Boolean key", primitiveMap.containsKey(Boolean.TRUE));

        // -----------------------------------------------------------------
        // Scenario 2: map contains a non‑primitive key. The method should
        // convert that key to its String representation. The method returns
        // false when the conversion does not cause a key collision (i.e., the
        // map size stays the same). The map must still contain the new String
        // key and no longer contain the original object key.
        // -----------------------------------------------------------------
        Object customKey = new Object() {
            @Override
            public String toString() {
                return "customKeyString";
            }
        };
        Map<Object, Object> mixedMap = new LinkedHashMap<>();
        mixedMap.put(customKey, "customValue");

        boolean changedMixed = JsonWriter.ensureJsonPrimitiveKeys(mixedMap);

        // The library returns false when the conversion does not alter the map size.
        assertFalse("Method should report no change when conversion does not affect map size", changedMixed);
        assertEquals("Map size should stay the same after key conversion", 1, mixedMap.size());
        assertTrue("Map should now contain the String representation of the custom key",
                mixedMap.containsKey("customKeyString"));
        assertFalse("Original custom object key should have been removed", mixedMap.containsKey(customKey));
        assertEquals("Value should be preserved after key conversion", "customValue", mixedMap.get("customKeyString"));
    }
}
