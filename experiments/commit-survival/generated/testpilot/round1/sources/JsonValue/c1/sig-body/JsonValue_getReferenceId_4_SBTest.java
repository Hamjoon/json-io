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

        // Set a non‑null reference id and verify the getter returns it
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);
        assertEquals("The reference id should match the value set via reflection",
                     expectedId, jsonValue.getReferenceId());

        // Set the reference id to null and verify the getter returns null
        refIdField.set(jsonValue, null);
        assertNull("The reference id should be null when the internal field is null",
                   jsonValue.getReferenceId());
    }
}
