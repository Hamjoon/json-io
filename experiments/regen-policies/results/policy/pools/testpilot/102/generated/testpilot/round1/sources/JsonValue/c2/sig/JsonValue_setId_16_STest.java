package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setId(long)}.
 */
public class JsonValue_setId_16_STest {

    @Test
    public void testSetId() throws Exception {
        // Create a JsonValue instance using reflection to avoid constructor‑signature issues.
        JsonValue jsonValue;
        try {
            jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // Fallback to the (Object) constructor that JsonValue provides in the library.
            jsonValue = JsonValue.class.getDeclaredConstructor(Object.class).newInstance((Object) null);
        }

        // Access the private 'id' field that setId is expected to modify.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // First assignment
        long firstId = 42L;
        jsonValue.setId(firstId);
        assertEquals("Id should be set to the first value", firstId, idField.getLong(jsonValue));

        // Second assignment – ensure the method overwrites the previous value.
        long secondId = 9_876_543_210L;
        jsonValue.setId(secondId);
        assertEquals("Id should be updated to the second value", secondId, idField.getLong(jsonValue));
    }
}
