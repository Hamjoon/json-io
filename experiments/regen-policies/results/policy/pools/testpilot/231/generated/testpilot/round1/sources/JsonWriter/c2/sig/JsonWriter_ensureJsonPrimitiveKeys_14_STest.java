package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

public class JsonWriter_ensureJsonPrimitiveKeys_14_STest {

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Prepare a map with a primitive key and a non‑primitive key
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("primitiveKey", 123); // already a JSON‑compatible key

        // Non‑primitive key: an anonymous object with a custom toString()
        Object nonPrimitiveKey = new Object() {
            @Override
            public String toString() {
                return "customKey";
            }
        };
        map.put(nonPrimitiveKey, "valueForCustomKey");

        // First invocation should convert the non‑primitive key to its string form
        boolean firstResult = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertTrue("Method should report that a conversion took place", firstResult);
        assertFalse("Original non‑primitive key should be removed", map.containsKey(nonPrimitiveKey));
        assertTrue("Map should now contain the string representation of the key", map.containsKey("customKey"));
        assertEquals("valueForCustomKey", map.get("customKey"));
        assertEquals(123, map.get("primitiveKey"));

        // Second invocation should find no further work to do
        boolean secondResult = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertFalse("Method should report no conversion when all keys are primitives", secondResult);
    }
}
