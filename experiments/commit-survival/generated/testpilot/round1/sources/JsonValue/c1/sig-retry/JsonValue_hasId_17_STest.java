package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 *
 * The test creates a {@code JsonValue} instance via {@link sun.misc.Unsafe}
 * (bypassing any constructor), verifies that {@code hasId()} returns {@code false}
 * when the internal {@code id} field is {@code null}, then sets the {@code id}
 * field to a non‑null value and verifies that {@code hasId()} returns {@code true}.
 *
 * Using {@code Unsafe} avoids the {@link java.lang.InstantiationException}
 * that occurs when trying to invoke a non‑accessible or non‑existent no‑arg
 * constructor.
 */
public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() throws Exception {
        // Obtain an instance of sun.misc.Unsafe
        sun.misc.Unsafe unsafe = getUnsafe();

        // Allocate a JsonValue instance without invoking any constructor
        JsonValue jsonValue = (JsonValue) unsafe.allocateInstance(JsonValue.class);

        // By default the internal id should be null → hasId() must be false.
        assertFalse("hasId() should be false when id is null", jsonValue.hasId());

        // Use reflection to set the private 'id' field to a non‑null value.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(jsonValue, "someUniqueId");

        // Now hasId() must return true.
        assertTrue("hasId() should be true when id is non‑null", jsonValue.hasId());
    }

    /**
     * Retrieves the {@code sun.misc.Unsafe} instance via reflection.
     *
     * @return the Unsafe instance
     * @throws Exception if the Unsafe field cannot be accessed
     */
    private static sun.misc.Unsafe getUnsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }
}
