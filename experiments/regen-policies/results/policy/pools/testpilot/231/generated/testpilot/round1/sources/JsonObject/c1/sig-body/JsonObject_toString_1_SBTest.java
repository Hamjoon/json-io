package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_toString_1_SBTest {

    @Test
    public void testToString() {
        // First scenario: typeString is set, target is non‑null
        JsonObject json1 = new JsonObject();
        json1.id = 123L;
        json1.typeString = "MyType";
        json1.type = null;               // not used because typeString is non‑null
        json1.target = new Object();     // any non‑null object
        json1.line = 10;
        json1.col = 20;
        json1.put("key", "value");       // size() == 1

        String expected1 = "JsonObject(id:123, type:MyType, target:MyType, line:10, col:20, size:1)";
        assertEquals("toString() with typeString set and non‑null target", expected1, json1.toString());

        // Second scenario: typeString is null, type is set, target is null
        JsonObject json2 = new JsonObject();
        json2.id = 0L;
        json2.typeString = null;
        json2.type = String.class;       // will be used because typeString is null
        json2.target = null;             // forces targetInfo to be "null"
        json2.line = 0;
        json2.col = 0;
        // no entries added, size() == 0

        String expected2 = "JsonObject(id:0, type:java.lang.String, target:null, line:0, col:0, size:0)";
        assertEquals("toString() with typeString null, type set and null target", expected2, json2.toString());
    }
}
