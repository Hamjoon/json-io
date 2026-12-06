package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Answers;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 * Verifies that the internal {@code refId} field is set to the supplied value
 * and that the {@code isFinished} flag is switched on, even when the supplied
 * value is {@code null}.
 *
 * The original test failed because {@code JsonValue} is abstract and cannot be
 * instantiated directly.  The fix uses a Mockito mock that calls real
 * methods (i.e. {@code Answers.CALLS_REAL_METHODS}) so the concrete
 * implementation of {@code setReferenceId} is exercised without needing a
 * concrete subclass.
 */
public class JsonValue_setReferenceId_5_SBTest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Arrange: create a mock JsonValue that calls real methods
        JsonValue jsonValue = mock(JsonValue.class, Answers.CALLS_REAL_METHODS);

        // Use reflection to obtain the private fields we need to inspect
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);

        // Act & Assert #1: set a non‑null reference id
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        assertEquals("refId should be set to the supplied non‑null value",
                     expectedId, refIdField.get(jsonValue));
        assertTrue("isFinished should be true after setting a non‑null id",
                   (Boolean) isFinishedField.get(jsonValue));

        // Act & Assert #2: set a null reference id (should still mark as finished)
        jsonValue.setReferenceId(null);

        assertNull("refId should be null after setting a null id",
                   refIdField.get(jsonValue));
        assertTrue("isFinished should remain true after setting a null id",
                   (Boolean) isFinishedField.get(jsonValue));
    }
}
