package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getId()}.
 */
public class JsonValue_getId_15_STest {

    @Test
    public void testGetId() throws Exception {
        // Try to locate a public constructor that accepts (Object, long) – this is the
        // typical constructor used by json‑io. If it exists we can directly verify that
        // the id supplied to the constructor is returned by getId().
        JsonValue jsonValue;
        long expectedId = 987654321L;

        try {
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class, long.class);
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance("sample", expectedId);
        } catch (NoSuchMethodException e) {
            // Fallback: use the no‑arg constructor (if any) and set the private id field via reflection.
            try {
                Constructor<JsonValue> noArgCtor = JsonValue.class.getDeclaredConstructor();
                noArgCtor.setAccessible(true);
                jsonValue = noArgCtor.newInstance();
            } catch (NoSuchMethodException ex) {
                // As a last resort, allocate an instance without invoking any constructor.
                // This works for most JVMs via reflection on the Unsafe class.
                // If this also fails, the test cannot proceed.
                throw new IllegalStateException("Unable to instantiate JsonValue for testing.", ex);
            }

            // Locate the private 'id' field and set it.
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.setLong(jsonValue, expectedId);
        }

        // Verify that getId() returns the id we supplied (or set) above.
        assertEquals("JsonValue#getId() should return the id assigned at construction or via reflection",
                     expectedId, jsonValue.getId());
    }
}
