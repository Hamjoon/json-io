package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getReferenceId_4_SBTest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Create an instance of JsonValue using the default constructor
        JsonValue jsonValue = new JsonValue();

        // Access the private 'refId' field via reflection
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);

        // ---- Scenario 1: refId is set to a non‑null value ----
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);
        assertEquals("getReferenceId() should return the value that was set", expectedId, jsonValue.getReferenceId());

        // ---- Scenario 2: refId is null ----
        refIdField.set(jsonValue, null);
        assertNull("getReferenceId() should return null when the reference id is not set", jsonValue.getReferenceId());
    }
}
