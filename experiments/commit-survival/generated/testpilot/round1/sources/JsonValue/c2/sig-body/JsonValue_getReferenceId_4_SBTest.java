package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getReferenceId_4_SBTest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Create a JsonValue instance using the default constructor
        JsonValue jsonValue = new JsonValue();

        // By default the reference id should be null
        assertNull("Reference ID should be null when not set", jsonValue.getReferenceId());

        // Use reflection to set the private 'refId' field to a known value
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);

        // Verify that getReferenceId returns the value we set
        assertEquals("Reference ID should match the value set via reflection",
                     expectedId, jsonValue.getReferenceId());
    }
}
