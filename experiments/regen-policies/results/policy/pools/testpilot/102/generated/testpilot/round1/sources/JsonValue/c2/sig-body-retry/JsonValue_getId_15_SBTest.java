package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getId()} method.
 *
 * The original test tried to instantiate {@code JsonValue} via a no‑arg constructor,
 * which does not exist in the library and caused an {@code InstantiationException}.
 * This version discovers a suitable constructor (any constructor that contains a {@code long}
 * parameter) and uses it to create an instance. If no such constructor is found, it falls
 * back to the default (no‑arg) constructor if present. After construction the test
 * verifies that {@code getId()} returns the expected value.
 */
public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // The value we expect to be returned by getId()
        long expectedId = 123456789L;

        // --------------------------------------------------------------------
        // 1) Create an instance of JsonValue using an appropriate constructor.
        // --------------------------------------------------------------------
        JsonValue jsonValue = createJsonValueInstance(expectedId);

        // --------------------------------------------------------------------
        // 2) If the constructor we used did not set the 'id' field, set it
        //    directly via reflection (covers edge‑cases where the constructor
        //    ignores the long argument).
        // --------------------------------------------------------------------
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long actualIdInField = idField.getLong(jsonValue);
        if (actualIdInField != expectedId) {
            idField.setLong(jsonValue, expectedId);
        }

        // --------------------------------------------------------------------
        // 3) Verify that getId() returns the value we set.
        // --------------------------------------------------------------------
        assertThat("JsonValue#getId() should return the value stored in the private 'id' field",
                jsonValue.getId(), Matchers.is(expectedId));
    }

    /**
     * Creates a {@link JsonValue} instance. The method looks for a constructor that
     * contains a {@code long} parameter (the typical constructor for JsonValue) and
     * supplies {@code id} as that argument. All other parameters are filled with
     * sensible default values (null, zero, false, etc.).
     *
     * @param id the id to pass to the constructor (if it accepts a long)
     * @return a new {@code JsonValue} instance
     * @throws Exception if instantiation fails
     */
    private JsonValue createJsonValueInstance(long id) throws Exception {
        Constructor<?>[] constructors = JsonValue.class.getDeclaredConstructors();

        // Try to find a constructor that has a long parameter (most likely the id)
        for (Constructor<?> ctor : constructors) {
            Class<?>[] paramTypes = ctor.getParameterTypes();
            for (int i = 0; i < paramTypes.length; i++) {
                if (paramTypes[i] == long.class) {
                    // We found a suitable constructor
                    ctor.setAccessible(true);
                    Object[] args = new Object[paramTypes.length];
                    for (int j = 0; j < paramTypes.length; j++) {
                        Class<?> p = paramTypes[j];
                        if (p == long.class) {
                            args[j] = id;                     // our expected id
                        } else if (p == int.class) {
                            args[j] = 0;
                        } else if (p == boolean.class) {
                            args[j] = false;
                        } else if (p == double.class) {
                            args[j] = 0.0d;
                        } else if (p == float.class) {
                            args[j] = 0.0f;
                        } else if (p == short.class) {
                            args[j] = (short) 0;
                        } else if (p == byte.class) {
                            args[j] = (byte) 0;
                        } else if (p == char.class) {
                            args[j] = '\0';
                        } else {
                            // For reference types use null (or an empty string for String)
                            args[j] = p == String.class ? "" : null;
                        }
                    }
                    return (JsonValue) ctor.newInstance(args);
                }
            }
        }

        // If we reach this point no constructor with a long parameter was found.
        // Fall back to a no‑arg constructor if it exists.
        for (Constructor<?> ctor : constructors) {
            if (ctor.getParameterCount() == 0) {
                ctor.setAccessible(true);
                return (JsonValue) ctor.newInstance();
            }
        }

        // As a last resort, use Unsafe to allocate the instance without invoking any constructor.
        // This path is rarely needed but keeps the test robust.
        sun.misc.Unsafe unsafe = getUnsafe();
        return (JsonValue) unsafe.allocateInstance(JsonValue.class);
    }

    /**
     * Retrieves the {@code Unsafe} instance via reflection.
     *
     * @return the platform {@code Unsafe}
     * @throws Exception if the field cannot be accessed
     */
    private static sun.misc.Unsafe getUnsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }
}
