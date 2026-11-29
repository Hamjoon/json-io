package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    @Test
    public void testGetType() {
        // String value – should be reported as STRING
        JsonValue stringVal = JsonValue.of("hello");
        assertEquals(JsonValue.Type.STRING, stringVal.getType());

        // Numeric value – should be reported as NUMBER
        JsonValue numberVal = JsonValue.of(42);
        assertEquals(JsonValue.Type.NUMBER, numberVal.getType());

        // Null value – should be reported as NULL
        JsonValue nullVal = JsonValue.of(null);
        assertEquals(JsonValue.Type.NULL, nullVal.getType());
    }
}
