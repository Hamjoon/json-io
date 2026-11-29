package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() throws Exception {
        // Obtain the JsonReader type constants via reflection (they are not public)
        Field fString = JsonReader.class.getDeclaredField("TYPE_STRING");
        fString.setAccessible(true);
        int TYPE_STRING = fString.getInt(null);

        Field fNull = JsonReader.class.getDeclaredField("TYPE_NULL");
        fNull.setAccessible(true);
        int TYPE_NULL = fNull.getInt(null);

        // Create a concrete instance of the abstract JsonValue using an anonymous subclass
        JsonValue jv = new JsonValue() {};

        // Simulate a populated JsonValue
        jv.value = "sample string";
        jv.type = TYPE_STRING;

        // Verify the pre‑condition
        assertEquals("sample string", jv.value);
        assertEquals(TYPE_STRING, jv.type);

        // Act: clear the JsonValue
        jv.clear();

        // Assert: after clear the value must be null and the type must be TYPE_NULL
        assertNull("value should be null after clear()", jv.value);
        assertEquals("type should be TYPE_NULL after clear()", TYPE_NULL, jv.type);
    }
}
