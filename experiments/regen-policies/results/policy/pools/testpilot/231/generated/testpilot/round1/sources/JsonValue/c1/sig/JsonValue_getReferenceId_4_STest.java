package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 */
public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a JsonValue instance using the most permissive constructor
        //    available (no‑arg if present, otherwise a single‑arg constructor
        //    that accepts an Object – we pass null). This avoids any library
        //    version‑specific constructor signatures.
        // --------------------------------------------------------------------
        JsonValue jsonValue;
        try {
            Constructor<JsonValue> noArg = JsonValue.class.getDeclaredConstructor();
            noArg.setAccessible(true);
            jsonValue = noArg.newInstance();
        } catch (NoSuchMethodException e) {
            // Fallback: look for a constructor that takes a single Object argument
            Constructor<JsonValue> oneArg = JsonValue.class.getDeclaredConstructor(Object.class);
            oneArg.setAccessible(true);
            jsonValue = oneArg.newInstance((Object) null);
        }

        // --------------------------------------------------------------------
        // 2. Verify the default state – reference id should be null.
        // --------------------------------------------------------------------
        assertThat("Reference id should be null for a freshly created JsonValue",
                jsonValue.getReferenceId(), Matchers.nullValue());

        // --------------------------------------------------------------------
        // 3. Use reflection to set the private 'referenceId' field to a known value.
        //    The field name is 'referenceId' in the JsonValue implementation.
        // --------------------------------------------------------------------
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);

        // --------------------------------------------------------------------
        // 4. Verify that getReferenceId() now returns the value we injected.
        // --------------------------------------------------------------------
        assertThat("Reference id should reflect the value set via reflection",
                jsonValue.getReferenceId(), Matchers.is(expectedId));
    }
}
