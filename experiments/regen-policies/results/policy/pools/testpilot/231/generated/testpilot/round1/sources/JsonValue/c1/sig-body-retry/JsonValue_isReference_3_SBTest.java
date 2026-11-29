package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that {@link JsonValue#isReference()} correctly reflects the state of the
 * internal {@code refId} field.  The test uses a concrete subclass of
 * {@code JsonValue} (JsonObject) because {@code JsonValue} itself is abstract.
 */
public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // Use a concrete subclass of JsonValue – JsonObject – which inherits the
        // refId field and the isReference() implementation.
        JsonValue jsonValue = new JsonObject();

        // By default refId should be null, so isReference() must return false.
        assertFalse("isReference() should be false when refId is null",
                    jsonValue.isReference());

        // Use reflection to set the private 'refId' field to a non‑null value.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, "someRefId");

        // Now isReference() should return true.
        assertTrue("isReference() should be true when refId is non‑null",
                   jsonValue.isReference());
    }
}
