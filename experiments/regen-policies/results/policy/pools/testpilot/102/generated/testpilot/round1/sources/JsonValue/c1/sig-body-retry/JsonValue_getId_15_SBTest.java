package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonValue#getId()}.
 *
 * The original test tried to instantiate {@link JsonValue} directly, but {@code JsonValue}
 * is an abstract class, which results in an {@link InstantiationException}.  To test the
 * {@code getId()} method we instantiate a concrete subclass – {@link JsonObject} – which
 * inherits the {@code id} field and the {@code getId()} implementation.
 */
public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // Use a concrete subclass of JsonValue; JsonObject has a public no‑arg constructor.
        JsonValue jsonValue = new JsonObject();

        // Set the private 'id' field to a known value via reflection.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 123456789L;
        idField.setLong(jsonValue, expectedId);

        // Verify that getId() returns the value we set.
        assertEquals("JsonValue#getId() should return the value stored in the private id field",
                     expectedId, jsonValue.getId());
    }
}
