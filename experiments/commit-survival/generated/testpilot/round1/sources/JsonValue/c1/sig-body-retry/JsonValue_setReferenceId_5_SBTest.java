package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_SBTest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Arrange: create a JsonValue mock that calls real methods (so we can test the concrete logic)
        JsonValue jsonValue = mock(JsonValue.class, CALLS_REAL_METHODS);

        // Act & Assert: set a non‑null reference id and verify the internal field is updated
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Object actual = refIdField.get(jsonValue);
        assertEquals("Reference id should be set to the provided value", expectedId, actual);

        // Act & Assert: set a null reference id and verify the internal field becomes null
        jsonValue.setReferenceId(null);
        actual = refIdField.get(jsonValue);
        assertNull("Reference id should be null after setting null", actual);
    }
}
