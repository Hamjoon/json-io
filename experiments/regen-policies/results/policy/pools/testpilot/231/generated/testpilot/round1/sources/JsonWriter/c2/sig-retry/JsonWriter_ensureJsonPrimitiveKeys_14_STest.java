package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Test for {@link JsonWriter#ensureJsonPrimitiveKeys(Map)}.
 *
 * The original test failed because the method expects a {@code Map<String, Object>}
 * but the test supplied a {@code Map<Object, Object>}.  At runtime the generic type
 * information is erased, however the method implementation casts the key to {@code String}
 * which caused the conversion logic to be bypassed.  By using a raw {@code Map}
 * (i.e. without generic type parameters) and passing it to the method via an unchecked
 * cast we can insert a non‑String key and verify that the method correctly converts it.
 */
public class JsonWriter_ensureJsonPrimitiveKeys_14_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Use a raw map so we can put a non‑String key without a compile‑time error.
        Map rawMap = new LinkedHashMap();

        // Primitive (JSON‑compatible) key – a plain String.
        rawMap.put("primitiveKey", 123);

        // Non‑primitive key: an anonymous object with a custom toString().
        Object nonPrimitiveKey = new Object() {
            @Override
            public String toString() {
                return "customKey";
            }
        };
        rawMap.put(nonPrimitiveKey, "valueForCustomKey");

        // First invocation should convert the non‑primitive key to its string form.
        boolean firstResult = JsonWriter.ensureJsonPrimitiveKeys(rawMap);
        assertTrue("Method should report that a conversion took place", firstResult);
        assertFalse("Original non‑primitive key should be removed", rawMap.containsKey(nonPrimitiveKey));
        assertTrue("Map should now contain the string representation of the key", rawMap.containsKey("customKey"));
        assertEquals("valueForCustomKey", rawMap.get("customKey"));
        assertEquals(123, rawMap.get("primitiveKey"));

        // Second invocation should find no further work to do.
        boolean secondResult = JsonWriter.ensureJsonPrimitiveKeys(rawMap);
        assertFalse("Method should report no conversion when all keys are primitives", secondResult);
    }
}
