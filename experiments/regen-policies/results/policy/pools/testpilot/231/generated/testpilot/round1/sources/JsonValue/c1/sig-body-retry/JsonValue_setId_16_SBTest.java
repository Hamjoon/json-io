package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class JsonValue_setId_16_SBTest {

    @Test
    public void testSetId() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) because JsonValue is abstract.
        JsonValue jsonValue = new JsonObject();

        // First assignment
        long firstId = 42L;
        jsonValue.setId(firstId);

        // Verify the private field 'id' was set correctly via reflection
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        assertEquals("First setId should store the correct value", firstId, idField.getLong(jsonValue));

        // Second assignment – ensure the value can be overwritten
        long secondId = 999L;
        jsonValue.setId(secondId);
        assertEquals("Second setId should overwrite the previous value", secondId, idField.getLong(jsonValue));
    }
}
