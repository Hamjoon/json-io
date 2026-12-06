package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonValue.Type;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    @Test
    public void testGetType() {
        // STRING type
        JsonValue stringVal = new JsonValue("hello", Type.STRING);
        assertEquals("Expected type STRING for a String value", Type.STRING, stringVal.getType());

        // NUMBER type
        JsonValue numberVal = new JsonValue(123, Type.NUMBER);
        assertEquals("Expected type NUMBER for an Integer value", Type.NUMBER, numberVal.getType());

        // BOOLEAN type
        JsonValue booleanVal = new JsonValue(Boolean.TRUE, Type.BOOLEAN);
        assertEquals("Expected type BOOLEAN for a Boolean value", Type.BOOLEAN, booleanVal.getType());

        // NULL type
        JsonValue nullVal = new JsonValue(null, Type.NULL);
        assertEquals("Expected type NULL for a null value", Type.NULL, nullVal.getType());

        // ARRAY type (using an empty array)
        JsonValue arrayVal = new JsonValue(new Object[0], Type.ARRAY);
        assertEquals("Expected type ARRAY for an array value", Type.ARRAY, arrayVal.getType());

        // OBJECT type (using a simple POJO)
        JsonValue objectVal = new JsonValue(new java.util.HashMap<>(), Type.OBJECT);
        assertEquals("Expected type OBJECT for a map value", Type.OBJECT, objectVal.getType());
    }
}
