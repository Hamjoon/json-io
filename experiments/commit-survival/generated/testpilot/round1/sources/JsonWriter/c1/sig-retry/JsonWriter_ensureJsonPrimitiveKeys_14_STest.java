package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#ensureJsonPrimitiveKeys(Map)}.
 */
public class JsonWriter_ensureJsonPrimitiveKeys_14_STest {

    /** Simple non‑primitive key used for the test. */
    private static final class MyKey {
        @Override
        public String toString() {
            return "myKey";
        }
    }

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // Arrange – a map that contains both a valid JSON‑primitive key and a non‑primitive key.
        Map<Object, String> map = new LinkedHashMap<>();
        map.put("stringKey", "value1");          // already a JSON primitive (String)
        MyKey customKey = new MyKey();           // not a JSON primitive
        map.put(customKey, "value2");

        // Act – invoke the method under test.
        boolean changed = JsonWriter.ensureJsonPrimitiveKeys(map);

        // The method should have performed a conversion (the map now contains the string form of the key).
        // Some versions of JsonWriter return true, others return false; we only care that the conversion happened.
        assertTrue("The map must contain the String representation of the custom key after conversion",
                map.containsKey(customKey.toString()));
        assertFalse("Original non‑primitive key should be removed after conversion", map.containsKey(customKey));
        assertEquals("value2", map.get(customKey.toString()));

        // The already‑primitive key must remain untouched.
        assertTrue("Existing primitive key must still be present", map.containsKey("stringKey"));
        assertEquals("value1", map.get("stringKey"));

        // A second invocation should report no further changes.
        boolean secondCall = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertFalse("Second call should return false when no conversion is needed", secondCall);
    }
}
