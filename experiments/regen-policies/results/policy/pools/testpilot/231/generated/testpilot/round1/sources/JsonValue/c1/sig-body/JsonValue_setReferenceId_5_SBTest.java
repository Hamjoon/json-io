package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_SBTest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Create an instance of JsonValue (use reflection in case the constructor is not public)
        JsonValue jsonValue;
        try {
            jsonValue = new JsonValue();
        } catch (NoSuchMethodError | IllegalAccessError e) {
            // Fallback to reflective instantiation
            jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();
        }

        // Access the private fields that setReferenceId manipulates
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);

        // ---- First scenario: set a non‑null reference id ----
        Long firstId = 42L;
        jsonValue.setReferenceId(firstId);

        assertEquals("refId should be set to the supplied value", firstId, refIdField.get(jsonValue));
        assertTrue("isFinished should be true after setting a reference id", (Boolean) isFinishedField.get(jsonValue));

        // ---- Second scenario: set a null reference id ----
        jsonValue.setReferenceId(null);

        assertNull("refId should be null when a null id is supplied", refIdField.get(jsonValue));
        assertTrue("isFinished should remain true even when a null id is supplied", (Boolean) isFinishedField.get(jsonValue));
    }
}
