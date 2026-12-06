package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 *
 * The test verifies that the method correctly stores the supplied reference id
 * (including {@code null}) and marks the {@link JsonValue} as finished.
 */
public class JsonValue_setReferenceId_5_SBTest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) that can be instantiated.
        JsonValue jsonValue = new JsonObject();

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

        // The field that records the finished state is named "finished" in JsonValue.
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);
        Object isFinished = finishedField.get(jsonValue);
        assertTrue("finished should be true after setting a reference id", (Boolean) isFinished);

        // --------------------------------------------------------------------
        // Second scenario: set a null reference id (should still mark as finished)
        // --------------------------------------------------------------------
        jsonValue.setReferenceId(null);

        Object actualRefIdAfterNull = refIdField.get(jsonValue);
        assertNull("refId should be null after setting a null reference id", actualRefIdAfterNull);

        Object isFinishedAfterNull = finishedField.get(jsonValue);
        assertTrue("finished should remain true after setting a null reference id", (Boolean) isFinishedAfterNull);
    }
}
