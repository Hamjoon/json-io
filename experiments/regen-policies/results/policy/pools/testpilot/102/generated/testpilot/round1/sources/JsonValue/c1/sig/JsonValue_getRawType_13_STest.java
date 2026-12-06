package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.*;

public class JsonValue_getRawType_13_STest {

    @Test
    public void testGetRawType() throws Exception {
        // The expected raw type we want JsonValue to report.
        Class<?> expectedRawType = HashMap.class;

        JsonValue jsonValue = null;

        // Try to find a constructor that accepts (Object, Class) – the typical JsonValue ctor.
        try {
            Constructor<?> ctor = JsonValue.class.getDeclaredConstructor(Object.class, Class.class);
            ctor.setAccessible(true);
            jsonValue = (JsonValue) ctor.newInstance(new HashMap<>(), expectedRawType);
        } catch (NoSuchMethodException ignored) {
            // If such a constructor does not exist, fall back to the no‑arg constructor
            // and set the private 'rawType' field via reflection.
            Constructor<?> defaultCtor = JsonValue.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            jsonValue = (JsonValue) defaultCtor.newInstance();

            Field rawField = JsonValue.class.getDeclaredField("rawType");
            rawField.setAccessible(true);
            rawField.set(jsonValue, expectedRawType);
        }

        assertNotNull("JsonValue instance should have been created", jsonValue);
        assertEquals("getRawType() should return the raw type supplied at construction",
                expectedRawType, jsonValue.getRawType());
    }
}
