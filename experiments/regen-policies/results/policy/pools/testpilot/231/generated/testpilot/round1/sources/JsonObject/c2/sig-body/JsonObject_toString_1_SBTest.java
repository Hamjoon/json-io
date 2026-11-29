package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        // ---------- first scenario: typeString null, target non‑null ----------
        JsonObject jo1 = new JsonObject();               // assume a public no‑arg ctor
        // populate map so size() returns a known value
        jo1.put("a", 1);
        jo1.put("b", 2);

        // set private fields via reflection
        setField(jo1, "id", 5);
        setField(jo1, "typeString", null);
        setField(jo1, "type", String.class);
        setField(jo1, "target", new Object());   // non‑null target
        setField(jo1, "line", 10);
        setField(jo1, "col", 20);

        String expected1 = "JsonObject(id:5, type:java.lang.String, target:java.lang.String, line:10, col:20, size:2)";
        assertEquals("toString() with non‑null target should use the type name for targetInfo", expected1, jo1.toString());

        // ---------- second scenario: typeString set, target null ----------
        JsonObject jo2 = new JsonObject();
        jo2.put("x", "value");

        setField(jo2, "id", 42);
        setField(jo2, "typeString", "customType");
        setField(jo2, "type", null);               // type ignored because typeString is set
        setField(jo2, "target", null);             // null target
        setField(jo2, "line", 1);
        setField(jo2, "col", 2);

        String expected2 = "JsonObject(id:42, type:customType, target:null, line:1, col:2, size:1)";
        assertEquals("toString() with null target should display 'null' for targetInfo", expected2, jo2.toString());
    }

    /** Helper to set a private field on a JsonObject instance. */
    private static void setField(JsonObject obj, String name, Object value) throws Exception {
        Field f = JsonObject.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(obj, value);
    }
}
