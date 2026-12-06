package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 *
 * The original test attempted to instantiate the abstract {@code JsonValue} class directly,
 * which caused a compilation error.  The fix uses a concrete subclass ({@code JsonObject})
 * that inherits the {@code referenceId} field, allowing the test to verify the behaviour
 * of {@code getReferenceId()} both when the field is unset and when it is set via reflection.
 */
public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Instance with no reference id set – should return null
        JsonValue withoutId = new JsonObject();   // concrete subclass of JsonValue
        assertNull("Reference id should be null when not set", withoutId.getReferenceId());

        // Instance where we manually set the private referenceId field via reflection
        JsonValue withId = new JsonObject();      // another concrete subclass
        Field refField = JsonValue.class.getDeclaredField("referenceId");
        refField.setAccessible(true);
        Long expectedId = 123L;
        refField.set(withId, expectedId);

        Long actualId = withId.getReferenceId();
        assertEquals("Reference id should match the value set via reflection", expectedId, actualId);
    }
}
