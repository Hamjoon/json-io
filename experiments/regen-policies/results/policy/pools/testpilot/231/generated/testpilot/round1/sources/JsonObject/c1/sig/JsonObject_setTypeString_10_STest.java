package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setTypeString_10_STest {

    @Test
    public void testSetTypeString() {
        JsonObject jo = new JsonObject();

        // Initially the type string should be null
        assertNull("Initial type string should be null", jo.getTypeString());

        // Set a non‑null type string and verify it is stored
        String type = "com.example.MyClass";
        jo.setTypeString(type);
        assertEquals("Type string should be set correctly", type, jo.getTypeString());

        // Setting the type string to null should clear the stored value
        jo.setTypeString(null);
        assertNull("Type string should be null after setting null", jo.getTypeString());
    }
}
