package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

public class JsonValue_getRawTypeName_14_SBTest {

    @Test
    public void testGetRawTypeName() {
        // JsonValue with a non‑null type should return the raw class name
        JsonValue withType = new JsonValue("someValue", List.class) { };
        assertEquals("java.util.List", withType.getRawTypeName());

        // JsonValue with a null type should return null
        JsonValue withoutType = new JsonValue("someValue", null) { };
        assertNull(withoutType.getRawTypeName());
    }
}
