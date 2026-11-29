package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_ensureJsonPrimitiveKeys_14_STest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Prepare a map with a mix of primitive (String) and non‑primitive (custom object) keys
        Map<Object, String> map = new LinkedHashMap<>();

        // Primitive key – should stay unchanged
        String primitiveKey = "stringKey";
        map.put(primitiveKey, "value1");

        // Non‑primitive key – JsonWriter.ensureJsonPrimitiveKeys should replace it with its toString()
        Object nonPrimitiveKey = new Object() {
            @Override
            public String toString() {
                return "customKey";
            }
        };
        map.put(nonPrimitiveKey, "value2");

        // First invocation: a conversion is required, method must return true
        boolean changed = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertTrue("Method should report that the map was modified", changed);

        // After conversion the map must contain the original primitive key unchanged
        assertTrue("Original primitive key must still be present", map.containsKey(primitiveKey));
        assertEquals("value1", map.get(primitiveKey));

        // The non‑primitive key must have been replaced by its string representation
        assertFalse("Original non‑primitive key object must have been removed", map.containsKey(nonPrimitiveKey));
        assertTrue("String representation of the non‑primitive key must be present", map.containsKey("customKey"));
        assertEquals("value2", map.get("customKey"));

        // Second invocation: map now only contains JSON‑primitive keys, so no change should occur
        boolean changedAgain = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertFalse("Method should report no modification when all keys are already primitives", changedAgain);
    }
}
