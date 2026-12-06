package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    @Test
    public void testGetType() {
        // String value – should be reported as STRING
        JsonValue stringVal = new JsonValue("hello", JsonValue.Type.STRING);
        assertEquals(JsonValue.Type.STRING, stringVal.getType());

        // Numeric value – should be reported as NUMBER
        JsonValue numberVal = new JsonValue(42, JsonValue.Type.NUMBER);
        assertEquals(JsonValue.Type.NUMBER, numberVal.getType());

        // Null value – should be reported as NULL
        JsonValue nullVal = new JsonValue(null, JsonValue.Type.NULL);
        assertEquals(JsonValue.Type.NULL, nullVal.getType());
    }
}
