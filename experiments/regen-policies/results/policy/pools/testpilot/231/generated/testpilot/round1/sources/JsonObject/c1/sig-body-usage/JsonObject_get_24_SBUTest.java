package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_get_24_SBUTest {

    @Test
    public void testGet() throws Exception {
        // -------------------------------------------------
        // Scenario 1: JsonObject has internal keys/items arrays
        // -------------------------------------------------
        JsonObject withArrays = new JsonObject();

        // Use reflection to inject the private fields that the parser would normally fill
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(withArrays, new Object[] { "first", "second", "third" });

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(withArrays, new Object[] { 1, 2, 3 });

        // Existing key should be found in the arrays
        assertEquals(2, withArrays.get("second"));
        // Missing key should return null (search stops after array scan)
        assertNull(withArrays.get("fourth"));

        // -------------------------------------------------
        // Scenario 2: JsonObject falls back to its jsonStore (a Map)
        // -------------------------------------------------
        JsonObject withMap = new JsonObject();

        // Populate via the public Map API – this populates jsonStore internally
        withMap.put("name", "Alice");
        withMap.put("age", 30);

        // Retrieval should delegate to jsonStore when keys/items are null
        assertEquals("Alice", withMap.get("name"));
        assertEquals(30, withMap.get("age"));
        // Non‑existent key should return null
        assertNull(withMap.get("unknown"));
    }
}
