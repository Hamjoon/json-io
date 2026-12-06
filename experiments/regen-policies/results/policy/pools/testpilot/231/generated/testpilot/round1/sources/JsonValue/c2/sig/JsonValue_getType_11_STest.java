package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    @Test
    public void testGetType() {
        // String value should report STRING type
        JsonValue stringVal = new JsonValue("hello", JsonValue.Type.STRING);
        assertEquals(JsonValue.Type.STRING, stringVal.getType());

        // Integer value should report NUMBER type
        JsonValue intVal = new JsonValue(42, JsonValue.Type.NUMBER);
        assertEquals(JsonValue.Type.NUMBER, intVal.getType());

        // Null value should report NULL type
        JsonValue nullVal = new JsonValue(null, JsonValue.Type.NULL);
        assertEquals(JsonValue.Type.NULL, nullVal.getType());
    }
}
