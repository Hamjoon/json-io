package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonObject_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        // ---------- first scenario: all fields set ----------
        JsonObject obj = new JsonObject();

        // set private fields via reflection
        Field idField = JsonObject.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(obj, "123");

        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(obj, String.class);

        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(obj, new Object());   // non‑null, value does not matter

        Field lineField = JsonObject.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(obj, 10);

        Field colField = JsonObject.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(obj, 20);

        // add two entries so size() returns 2
        obj.put("a", 1);
        obj.put("b", 2);

        String expected = "JsonObject(id:123, type:java.lang.String, target:java.lang.String, line:10, col:20, size:2)";
        assertEquals(expected, obj.toString());

        // ---------- second scenario: null type and null target ----------
        JsonObject obj2 = new JsonObject();

        // id set, type null, target null, line/col zero (default)
        Field idField2 = JsonObject.class.getDeclaredField("id");
        idField2.setAccessible(true);
        idField2.set(obj2, "xyz");

        // type left null (default)
        // target left null (default)

        // no entries, size() = 0
        String expected2 = "JsonObject(id:xyz, type:not set, target:null, line:0, col:0, size:0)";
        assertEquals(expected2, obj2.toString());
    }
}
