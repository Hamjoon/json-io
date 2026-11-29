package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#isReference()}.
 */
public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) for instantiation.
        JsonValue jsonValue = new JsonObject();

        // By default the internal refId should be null → isReference() must return false.
        assertFalse("Expected isReference() to be false when refId is null", jsonValue.isReference());

        // Use reflection to set the private 'refId' field to a non‑null value.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, "someRefId");

        // Now isReference() should return true.
        assertTrue("Expected isReference() to be true when refId is non‑null", jsonValue.isReference());

        // Reset the field back to null and verify false again.
        refIdField.set(jsonValue, null);
        assertFalse("Expected isReference() to be false after resetting refId to null", jsonValue.isReference());
    }
}
