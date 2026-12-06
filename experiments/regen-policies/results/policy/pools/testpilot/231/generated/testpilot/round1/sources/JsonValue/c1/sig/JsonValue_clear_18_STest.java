package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonValue and give it a non‑null state
        JsonValue jv = new JsonValue();
        jv.value = "sample string";
        jv.type = JsonReader.TYPE_STRING;   // simulate a populated value

        // Verify the pre‑condition
        assertEquals("sample string", jv.value);
        assertEquals(JsonReader.TYPE_STRING, jv.type);

        // Act: clear the JsonValue
        jv.clear();

        // Assert: after clear the value must be null and the type must be TYPE_NULL
        assertNull("value should be null after clear()", jv.value);
        assertEquals("type should be TYPE_NULL after clear()", JsonReader.TYPE_NULL, jv.type);
    }
}
