package com.cedarsoftware.io;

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

        // -----------------------------------------------------------------
        // Use reflection to set the private fields that influence toString().
        // The actual field names in JsonObject are:
        //   - id      : int
        //   - type    : Class<?> (or String, depending on version)
        //   - target  : Object
        //   - line    : int
        //   - col     : int
        // -----------------------------------------------------------------

        // id
        Field idField = JsonObject.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setInt(obj, 123);

        // type (the field is named "type" in the current JsonObject implementation)
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        // The toString() implementation prints the class name, so we store the Class object.
        typeField.set(obj, String.class);

        // target (use a String instance so that target.getClass().getName() == java.lang.String)
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(obj, "dummy");

        // line
        Field lineField = JsonObject.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(obj, 10);

        // col
        Field colField = JsonObject.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(obj, 20);

        // Expected string based on the current implementation of JsonObject.toString()
        String expected = "JsonObject(id:123, type:java.lang.String, target:java.lang.String, line:10, col:20, size:2)";

        // Verify that toString() produces the expected representation
        assertEquals(expected, obj.toString());
    }
}
