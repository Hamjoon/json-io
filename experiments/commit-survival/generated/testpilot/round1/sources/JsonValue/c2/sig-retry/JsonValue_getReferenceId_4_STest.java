package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 */
public class JsonValue_getReferenceId_4_STest {

    /**
     * Creates a {@link JsonValue} instance using the most permissive constructor that is
     * available in the current version of the library.  The original test assumed a
     * no‑arg constructor, but {@code JsonValue} does not provide one (it is either
     * abstract or only has package‑private constructors with arguments).  This helper
     * therefore looks for any constructor, makes it accessible and supplies {@code null}
     * for all parameters.
     */
    private static JsonValue createJsonValueInstance() throws Exception {
        // Try the no‑arg constructor first – if it exists we can use it directly.
        try {
            Constructor<JsonValue> noArg = JsonValue.class.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (NoSuchMethodException ignored) {
            // No no‑arg constructor – fall back to the first available constructor.
        }

        // Find any declared constructor (including private/package‑private ones).
        Constructor<?>[] ctors = JsonValue.class.getDeclaredConstructors();
        if (ctors.length == 0) {
            throw new IllegalStateException("JsonValue has no declared constructors");
        }

        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);

        // Prepare an argument array filled with nulls (all parameters are reference types).
        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            args[i] = null;
        }

        return (JsonValue) ctor.newInstance(args);
    }

    @Test
    public void testGetReferenceId() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a JsonValue instance using the most permissive constructor.
        // -----------------------------------------------------------------
        JsonValue jsonValue = createJsonValueInstance();

        // By default a newly created JsonValue should have no reference id.
        assertNull("Reference id should be null for a fresh JsonValue", jsonValue.getReferenceId());

        // -----------------------------------------------------------------
        // 2. Inject a reference id via reflection and verify that the getter
        //    returns the injected value.
        // -----------------------------------------------------------------
        Long expectedId = 42L;
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, expectedId);

        assertEquals("Getter should return the injected reference id", expectedId, jsonValue.getReferenceId());
    }
}
