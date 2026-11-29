package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 *
 * The test verifies that the method correctly stores the supplied reference id
 * (including {@code null}) and marks the JsonValue as finished.
 */
public class JsonValue_setReferenceId_5_SBTest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Create a fresh JsonValue instance (the class has a public no‑arg constructor)
        JsonValue jsonValue = new JsonValue();

        // --------------------------------------------------------------------
        // First scenario: set a non‑null reference id
        // --------------------------------------------------------------------
        Long expectedId = 42L;
        jsonValue.setReferenceId(expectedId);

        // Use reflection to read the private fields that setReferenceId mutates
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Object actualRefId = refIdField.get(jsonValue);
        assertEquals("refId should be set to the supplied value", expectedId, actualRefId);

        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        Object isFinished = finishedField.get(jsonValue);
        assertTrue("isFinished should be true after setting a reference id", (Boolean) isFinished);

        // --------------------------------------------------------------------
        // Second scenario: set a null reference id (should still mark as finished)
        // --------------------------------------------------------------------
        jsonValue.setReferenceId(null);

        Object actualRefIdAfterNull = refIdField.get(jsonValue);
        assertNull("refId should be null after setting a null reference id", actualRefIdAfterNull);

        Object isFinishedAfterNull = finishedField.get(jsonValue);
        assertTrue("isFinished should remain true after setting a null reference id", (Boolean) isFinishedAfterNull);
    }
}
