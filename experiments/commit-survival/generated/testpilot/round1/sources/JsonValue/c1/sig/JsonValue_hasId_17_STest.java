package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 *
 * The test creates a {@code JsonValue} instance via reflection,
 * verifies that {@code hasId()} returns {@code false} when the internal
 * {@code id} field is {@code null}, then sets the {@code id} field to a
 * non‑null value and verifies that {@code hasId()} returns {@code true}.
 *
 * This approach works regardless of the visibility of the constructors
 * or the {@code id} field in the library implementation.
 */
public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() throws Exception {
        // Obtain a no‑arg constructor (may be private) and instantiate JsonValue.
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance();

        // By default the internal id should be null → hasId() must be false.
        assertFalse("hasId() should be false when id is null", jsonValue.hasId());

        // Use reflection to set the private 'id' field to a non‑null value.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(jsonValue, "someUniqueId");

        // Now hasId() must return true.
        assertTrue("hasId() should be true when id is non‑null", jsonValue.hasId());
    }
}
