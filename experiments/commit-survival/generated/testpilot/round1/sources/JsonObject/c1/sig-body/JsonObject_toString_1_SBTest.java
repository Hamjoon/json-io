package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code toString()} implementation of {@link JsonObject}.
 */
public class JsonObject_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create an empty JsonObject (it behaves like a Map)
        JsonObject obj = new JsonObject();

        // Populate the map so that size() returns a known value
        obj.put("first", 1);
        obj.put("second", 2);

        // Use reflection to set the private fields that influence toString()
        Field idField = JsonObject.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setInt(obj, 123);

        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(obj, String.class);   // javaType = java.lang.String

        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(obj, new Object());     // non‑null target

        Field lineField = JsonObject.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(obj, 10);

        Field colField = JsonObject.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(obj, 20);

        // Expected string based on the implementation comment
        String expected = "JsonObject(id:123, type:java.lang.String, target:java.lang.String, line:10, col:20, size:2)";

        // Verify that toString() produces the expected representation
        assertEquals(expected, obj.toString());
    }
}
