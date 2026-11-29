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
        // First JsonObject: all fields set, non‑null target, one entry (size = 1)
        JsonObject jo = new JsonObject();
        setField(jo, "id", 123);
        setField(jo, "type", String.class);          // field name is "type" in current JsonObject implementation
        setField(jo, "target", new Object());        // non‑null target
        setField(jo, "line", 10);
        setField(jo, "col", 20);
        jo.put("key", "value");                      // size() will be 1

        String expected = "JsonObject(id:123, type:java.lang.String, target:java.lang.String, line:10, col:20, size:1)";
        assertEquals(expected, jo.toString());

        // Second JsonObject: target is null, no entries (size = 0)
        JsonObject jo2 = new JsonObject();
        setField(jo2, "id", 456);
        setField(jo2, "type", Integer.class);       // field name is "type"
        setField(jo2, "target", null);               // null target
        setField(jo2, "line", 5);
        setField(jo2, "col", 6);
        // no entries added, size() will be 0

        String expected2 = "JsonObject(id:456, type:java.lang.Integer, target:null, line:5, col:6, size:0)";
        assertEquals(expected2, jo2.toString());
    }

    /**
     * Utility method to set a private or package‑private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
