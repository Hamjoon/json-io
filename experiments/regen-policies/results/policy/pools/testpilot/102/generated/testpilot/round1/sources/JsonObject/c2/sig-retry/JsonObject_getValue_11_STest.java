package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_11_STest {

    /**
     * Verifies that {@code JsonObject#getValue()} returns the exact value that was supplied to the
     * {@code JsonObject} at construction time – both for a non‑null value and for {@code null}.
     *
     * @throws Exception if reflection fails to locate a suitable constructor or field.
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
     * Creates a {@link JsonObject} instance using reflection.
     *
     * <p>The {@code JsonObject} class does not expose a public constructor that directly
     * accepts a single {@code Object} argument.  Instead we create an instance via the
     * no‑arg constructor (which exists) and then inject the desired value into the
     * private {@code value} field.  If the field name changes in a future version,
     * the test will fail with a clear exception, making the problem obvious.</p>
     *
     * @param value the value to wrap inside the JsonObject
     * @return a new JsonObject wrapping {@code value}
     * @throws Exception if a suitable constructor or field cannot be found or accessed
     */
    private JsonObject instantiateJsonObject(Object value) throws Exception {
        // 1. Try to use a no‑arg constructor (present in all JsonObject versions)
        Constructor<JsonObject> ctor = JsonObject.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonObject instance = ctor.newInstance();

        // 2. Locate the private field that stores the wrapped value.
        //    In json‑io the field is named "value".  If it is not present we fall back
        //    to any single‑argument constructor that might exist.
        Field valueField;
        try {
            valueField = JsonObject.class.getDeclaredField("value");
            valueField.setAccessible(true);
            valueField.set(instance, value);
        } catch (NoSuchFieldException nsfe) {
            // Fallback: look for a constructor that accepts a single Object (or compatible) argument.
            for (Constructor<?> c : JsonObject.class.getDeclaredConstructors()) {
                Class<?>[] params = c.getParameterTypes();
                if (params.length == 1 && params[0].isAssignableFrom(value == null ? Object.class : value.getClass())) {
                    c.setAccessible(true);
                    return (JsonObject) c.newInstance(value);
                }
            }
            // If we reach here, we cannot initialise the object.
            throw new IllegalStateException("Unable to locate a suitable way to instantiate JsonObject for testing.", nsfe);
        }

        return instance;
    }
}
