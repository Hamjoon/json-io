package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Answers;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

/**
 * Fixed test for {@link JsonValue#getReferenceId()}.
 *
 * The original test tried to instantiate {@code JsonValue} directly, but the class is abstract.
 * We now create a mock that calls real methods for the concrete parts of the class (including
 * {@code getReferenceId()}) while providing dummy implementations for the abstract methods.
 */
public class JsonValue_getReferenceId_4_SBTest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Create a mock of the abstract JsonValue that calls real methods for non‑abstract members
        JsonValue jsonValue = mock(JsonValue.class, Answers.CALLS_REAL_METHODS);

        // Access the private 'refId' field via reflection
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);

        // ---- Scenario 1: refId is set to a non‑null value ----
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);
        assertEquals("getReferenceId() should return the value that was set",
                expectedId, jsonValue.getReferenceId());

        // ---- Scenario 2: refId is null ----
        refIdField.set(jsonValue, null);
        assertNull("getReferenceId() should return null when the reference id is not set",
                jsonValue.getReferenceId());
    }
}
