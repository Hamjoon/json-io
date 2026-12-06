package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_11_STest {

    /**
     * Verifies that {@code JsonObject#getValue()} returns the exact value that was supplied to the
     * {@code JsonObject} at construction time – both for a non‑null value and for {@code null}.
     *
     * @throws Exception if reflection fails to locate a suitable constructor.
     */
    @Test
    public void testGetValue() throws Exception {
        // ----- non‑null value -------------------------------------------------
        String expected = "hello world";
        JsonObject nonNull = instantiateJsonObject(expected);
        assertEquals("The value returned by getValue() should match the constructor argument",
                     expected, nonNull.getValue());

        // ----- null value -----------------------------------------------------
        JsonObject nullObj = instantiateJsonObject(null);
        assertNull("When constructed with null, getValue() must return null", nullObj.getValue());
    }

    /**
     * Creates a {@link JsonObject} instance using reflection.  The JsonObject class in json‑io
     * provides a public constructor that accepts a single {@code Object} argument (the wrapped value).
     * If such a constructor is not present, the test will fail with a clear exception.
     *
     * @param value the value to wrap inside the JsonObject
     * @return a new JsonObject wrapping {@code value}
     * @throws Exception if a suitable constructor cannot be found or instantiated
     */
    private JsonObject instantiateJsonObject(Object value) throws Exception {
        // Look for a public constructor that takes a single Object (or a super‑type) argument.
        for (Constructor<?> ctor : JsonObject.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0].isAssignableFrom(Object.class)) {
                ctor.setAccessible(true);
                return (JsonObject) ctor.newInstance(value);
            }
        }
        // If we reach this point, the expected constructor does not exist.
        throw new IllegalStateException("Unable to locate a suitable JsonObject constructor for testing.");
    }
}
