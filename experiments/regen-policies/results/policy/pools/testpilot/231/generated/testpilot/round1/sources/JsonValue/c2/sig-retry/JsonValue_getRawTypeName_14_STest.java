package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getRawTypeName_14_STest {

    @Test
    public void testGetRawTypeName() {
        // JsonValue constructed with an explicit raw type name
        JsonValue withName = new JsonValue("hello", String.class, "java.lang.String") {
            // anonymous concrete subclass – no additional behavior needed
        };
        assertEquals("java.lang.String", withName.getRawTypeName());

        // JsonValue constructed with a null raw type name should return null
        JsonValue withoutName = new JsonValue(123, Integer.class, null) {
            // anonymous concrete subclass – no additional behavior needed
        };
        assertNull(withoutName.getRawTypeName());
    }
}
