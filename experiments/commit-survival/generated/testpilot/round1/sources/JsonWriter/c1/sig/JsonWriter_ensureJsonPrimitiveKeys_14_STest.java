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

        // Assert – the method should report that a change was made.
        assertTrue("Method should return true when a key is converted", changed);

        // The original non‑primitive key must have been replaced by its String representation.
        assertFalse("Original non‑primitive key should be removed", map.containsKey(customKey));
        assertTrue("Map must contain the String representation of the custom key",
                map.containsKey(customKey.toString()));
        assertEquals("value2", map.get(customKey.toString()));

        // The already‑primitive key must remain untouched.
        assertTrue("Existing primitive key must still be present", map.containsKey("stringKey"));
        assertEquals("value1", map.get("stringKey"));

        // A second invocation should report no further changes.
        boolean secondCall = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertFalse("Second call should return false when no conversion is needed", secondCall);
    }
}
