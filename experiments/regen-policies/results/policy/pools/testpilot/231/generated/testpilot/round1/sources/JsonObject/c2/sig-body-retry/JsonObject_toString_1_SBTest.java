package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_toString_1_SBTest {

    @Test
    public void testToString() {
        // ---------- first scenario: typeString null, target non‑null ----------
        JsonObject jo1 = new JsonObject();               // public no‑arg ctor
        jo1.put("a", 1);
        jo1.put("b", 2);

        // set fields directly – they are public in JsonObject
        jo1.id = 5;
        jo1.typeString = null;
        jo1.type = String.class;
        jo1.target = new Object();   // non‑null target
        jo1.line = 10;
        jo1.col = 20;

        String expected1 = "JsonObject(id:5, type:java.lang.String, target:java.lang.String, line:10, col:20, size:2)";
        assertEquals("toString() with non‑null target should use the type name for targetInfo",
                     expected1, jo1.toString());

        // ---------- second scenario: typeString set, target null ----------
        JsonObject jo2 = new JsonObject();
        jo2.put("x", "value");

        jo2.id = 42;
        jo2.typeString = "customType";
        jo2.type = null;               // ignored because typeString is set
        jo2.target = null;             // null target
        jo2.line = 1;
        jo2.col = 2;

        String expected2 = "JsonObject(id:42, type:customType, target:null, line:1, col:2, size:1)";
        assertEquals("toString() with null target should display 'null' for targetInfo",
                     expected2, jo2.toString());
    }
}
