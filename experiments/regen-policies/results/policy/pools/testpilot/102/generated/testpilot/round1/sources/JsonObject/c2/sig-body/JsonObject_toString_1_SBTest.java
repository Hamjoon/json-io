package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a fresh JsonObject (it extends LinkedHashMap)
        JsonObject json = new JsonObject();

        // Populate the map so size() returns a known value
        json.put("first", 1);
        json.put("second", "two");

        // Use reflection to set the package‑private fields that influence toString()
        Field idField = JsonObject.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setInt(json, 123);

        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, String.class);   // type = java.lang.String

        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(json, "someTarget"); // non‑null target

        Field lineField = JsonObject.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(json, 10);

        Field colField = JsonObject.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(json, 20);

        // Build the expected string according to the implementation comment
        String expected = "JsonObject(id:123, type:java.lang.String, target:java.lang.String, line:10, col:20, size:2)";

        // Verify that toString() produces the expected representation
        assertEquals(expected, json.toString());
    }
}
