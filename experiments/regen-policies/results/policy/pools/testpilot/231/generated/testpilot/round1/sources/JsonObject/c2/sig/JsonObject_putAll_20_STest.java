package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#putAll(Map)}.
 */
public class JsonObject_putAll_20_STest {

    @Test
    public void testPutAll() {
        // Arrange – create a JsonObject with some initial entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("a", 1);
        jsonObject.put("b", "old");

        // Prepare a map to be merged into the JsonObject
        Map<String, Object> source = new HashMap<>();
        source.put("b", "new");               // should overwrite existing key
        source.put("c", 3);                   // new entry
        JsonObject nested = new JsonObject(); // nested JsonObject as a value
        nested.put("inner", "value");
        source.put("d", nested);              // another new entry

        // Act – merge the map
        jsonObject.putAll(source);

        // Assert – verify size and contents
        assertEquals("JsonObject should contain four entries after putAll", 4, jsonObject.size());
        assertEquals("Existing key 'a' must stay unchanged", 1, jsonObject.get("a"));
        assertEquals("Key 'b' must be overwritten by the map value", "new", jsonObject.get("b"));
        assertEquals("Key 'c' must be added from the map", 3, jsonObject.get("c"));
        assertSame("Key 'd' must reference the same nested JsonObject instance", nested, jsonObject.get("d"));

        // Verify that putAll throws NPE when a null map is supplied
        try {
            jsonObject.putAll(null);
            fail("Expected NullPointerException when calling putAll(null)");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
