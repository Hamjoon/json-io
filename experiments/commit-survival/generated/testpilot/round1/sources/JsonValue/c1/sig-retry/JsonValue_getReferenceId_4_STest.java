package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 *
 * The original test attempted to instantiate {@link JsonValue} directly, which is an
 * abstract class and therefore cannot be instantiated.  The fix creates an instance of a
 * concrete subclass ({@link JsonObject}) that inherits the {@code referenceId} field and
 * the {@code getReferenceId()} method.  The rest of the test logic remains unchanged.
 */
public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Use a concrete subclass of JsonValue that can be instantiated.
        JsonObject jsonValue = new JsonObject();

        // Verify the default state returns null
        assertNull("Reference id should be null before it is set", jsonValue.getReferenceId());

        // Use reflection to set the private 'referenceId' field declared in JsonValue
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);

        // Verify that getReferenceId returns the value we set
        assertEquals("Reference id should match the value set via reflection",
                     expectedId, jsonValue.getReferenceId());
    }
}
