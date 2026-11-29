package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Instance with no reference id set – should return null
        JsonValue withoutId = new JsonValue();
        assertNull("Reference id should be null when not set", withoutId.getReferenceId());

        // Instance where we manually set the private referenceId field via reflection
        JsonValue withId = new JsonValue();
        Field refField = JsonValue.class.getDeclaredField("referenceId");
        refField.setAccessible(true);
        Long expectedId = 123L;
        refField.set(withId, expectedId);

        Long actualId = withId.getReferenceId();
        assertEquals("Reference id should match the value set via reflection", expectedId, actualId);
    }
}
