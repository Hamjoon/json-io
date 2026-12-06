package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_ensureJsonPrimitiveKeys_14_STest {

    @Test
    public void testEnsureJsonPrimitiveKeys() throws Exception {
        // Build a map that contains a mix of JSON‑primitive keys and a non‑primitive key.
        Map<Object, Object> map = new HashMap<>();

        String stringKey = "stringKey";
        Integer intKey = 42;

        // a custom key that is not a JSON primitive
        Object customKey = new Object() {
            @Override
            public String toString() {
                return "CustomKey";
            }
        };

        map.put(stringKey, "value1");
        map.put(intKey, "value2");
        map.put(customKey, "value3");

        // Call the method under test
        boolean changed = JsonWriter.ensureJsonPrimitiveKeys(map);

        // The method must report that it performed a conversion
        assertTrue("ensureJsonPrimitiveKeys should return true when a non‑primitive key is present", changed);

        // The original non‑primitive key must have been removed
        assertFalse("Original custom key should no longer be present in the map", map.containsKey(customKey));

        // The map must still contain the same number of entries (the key was replaced, not removed)
        assertEquals("Map should still contain three entries after conversion", 3, map.size());

        // Locate the key that replaced the custom key
        Object replacementKey = null;
        for (Object k : map.keySet()) {
            if (!k.equals(stringKey) && !k.equals(intKey)) {
                replacementKey = k;
                break;
            }
        }
        assertNotNull("A replacement key for the custom key must be present", replacementKey);

        // The replacement can be either a String (the toString() of the original key) or a JsonValue wrapper.
        if (replacementKey instanceof String) {
            assertEquals("When converted to a String, the key must equal the original toString()", customKey.toString(), replacementKey);
        } else {
            // Expect a JsonValue instance that holds the original key
            assertTrue("When not a String, the replacement key should be a JsonValue", replacementKey instanceof JsonValue);
            JsonValue jsonValue = (JsonValue) replacementKey;

            // Use reflection to read the private 'value' field of JsonValue
            Field valueField = JsonValue.class.getDeclaredField("value");
            valueField.setAccessible(true);
            Object inner = valueField.get(jsonValue);

            assertEquals("JsonValue should wrap the original custom key", customKey, inner);
        }
    }
}
