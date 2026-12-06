package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getRawTypeName_14_SBTest {

    @Test
    public void testGetRawTypeName() throws Exception {
        // Create a JsonValue instance (uses the default constructor)
        JsonValue jsonValue = new JsonValue();

        // Access the private 'type' field via reflection
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // 1. When 'type' is non‑null, getRawTypeName() should return the raw class name.
        typeField.set(jsonValue, String.class);
        assertEquals("java.lang.String", jsonValue.getRawTypeName());

        // 2. When 'type' is null, getRawTypeName() should return null.
        typeField.set(jsonValue, null);
        assertNull(jsonValue.getRawTypeName());
    }
}
