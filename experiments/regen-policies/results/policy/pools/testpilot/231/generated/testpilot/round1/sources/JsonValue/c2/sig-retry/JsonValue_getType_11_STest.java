package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    @Test
    public void testGetType() {
        // String value should report STRING type
        JsonValue stringVal = new JsonString("hello");
        assertEquals(JsonValue.Type.STRING, stringVal.getType());

        // Integer value should report NUMBER type
        JsonValue intVal = new JsonNumber(42);
        assertEquals(JsonValue.Type.NUMBER, intVal.getType());

        // Null value should report NULL type
        JsonValue nullVal = new JsonNull();
        assertEquals(JsonValue.Type.NULL, nullVal.getType());
    }
}
