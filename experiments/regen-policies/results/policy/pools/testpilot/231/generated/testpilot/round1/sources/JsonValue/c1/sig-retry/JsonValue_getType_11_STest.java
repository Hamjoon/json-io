package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    @Test
    public void testGetType() {
        // STRING type
        JsonValue stringVal = JsonValue.create("hello");
        assertEquals("Expected type STRING for a String value",
                "STRING", stringVal.getType().name());

        // NUMBER type
        JsonValue numberVal = JsonValue.create(123);
        assertEquals("Expected type NUMBER for an Integer value",
                "NUMBER", numberVal.getType().name());

        // BOOLEAN type
        JsonValue booleanVal = JsonValue.create(Boolean.TRUE);
        assertEquals("Expected type BOOLEAN for a Boolean value",
                "BOOLEAN", booleanVal.getType().name());

        // NULL type
        JsonValue nullVal = JsonValue.create(null);
        assertEquals("Expected type NULL for a null value",
                "NULL", nullVal.getType().name());

        // ARRAY type (using an empty array)
        JsonValue arrayVal = JsonValue.create(new Object[0]);
        assertEquals("Expected type ARRAY for an array value",
                "ARRAY", arrayVal.getType().name());

        // OBJECT type (using a simple POJO / map)
        JsonValue objectVal = JsonValue.create(new java.util.HashMap<>());
        assertEquals("Expected type OBJECT for a map value",
                "OBJECT", objectVal.getType().name());
    }
}
